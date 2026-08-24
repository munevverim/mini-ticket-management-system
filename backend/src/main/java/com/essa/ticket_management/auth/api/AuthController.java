package com.essa.ticket_management.auth.api;

import com.essa.ticket_management.auth.api.dto.*;
import com.essa.ticket_management.auth.application.AuthResult;
import com.essa.ticket_management.auth.application.AuthenticationService;
import com.essa.ticket_management.auth.infrastructure.security.ClientIpResolver;
import com.essa.ticket_management.auth.infrastructure.security.RefreshTokenCookieFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.essa.ticket_management.auth.application.exception.AccessTokenInvalidException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationService authenticationService;
    private final com.essa.ticket_management.auth.application.PasswordResetService passwordResetService;
    private final ClientIpResolver clientIpResolver;
    private final RefreshTokenCookieFactory refreshTokenCookies;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        AuthResult result = authenticationService.login(request, clientIpResolver.resolve(httpRequest));
        setRefreshCookie(httpResponse, refreshTokenCookies.issue(result.refreshToken(), result.persistent()));
        return result.response();
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@CookieValue(value = "refreshToken", required = false) String refreshToken, HttpServletResponse httpResponse) {
        AuthResult result = authenticationService.refresh(refreshToken);
        setRefreshCookie(httpResponse, refreshTokenCookies.issue(result.refreshToken(), result.persistent()));
        return result.response();
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) { passwordResetService.request(request.email()); }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) { passwordResetService.reset(request.token(),request.password()); }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                       @CookieValue(value = "refreshToken", required = false) String refreshToken,
                       HttpServletResponse httpResponse) {
        authenticationService.logout(bearerToken(authorization), refreshToken);
        setRefreshCookie(httpResponse, refreshTokenCookies.clear());
    }

    private void setRefreshCookie(HttpServletResponse response, ResponseCookie cookie) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String bearerToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ") || authorization.length() == 7) {
            throw new AccessTokenInvalidException();
        }
        return authorization.substring(7);
    }
}
