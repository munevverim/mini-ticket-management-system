package com.essa.ticket_management.auth.infrastructure.email;
import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.stereotype.Component;import org.springframework.web.client.RestClient;import java.util.Map;
@Component public class ResendEmailClient {
 @Value("${app.resend.api-key:}") private String apiKey;@Value("${app.resend.from:TicketFlow <onboarding@resend.dev>}") private String from;
 public void sendPasswordReset(String to,String link){if(apiKey.isBlank())throw new IllegalStateException("RESEND_API_KEY is not configured");RestClient.builder().baseUrl("https://api.resend.com").defaultHeader(HttpHeaders.AUTHORIZATION,"Bearer "+apiKey).build().post().uri("/emails").contentType(MediaType.APPLICATION_JSON).header("Idempotency-Key","password-reset-"+link.substring(link.indexOf("token=")+6)).body(Map.of("from",from,"to",new String[]{to},"subject","TicketFlow şifre sıfırlama","html","<h2>Şifrenizi sıfırlayın</h2><p>Bu bağlantı 30 dakika geçerlidir.</p><p><a href=\""+link+"\">Yeni şifre oluştur</a></p><p>Bu isteği siz yapmadıysanız e-postayı yok sayın.</p>")).retrieve().toBodilessEntity();}
}
