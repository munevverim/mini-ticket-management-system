package com.essa.ticket_management.auth.application;

public interface LoginProtectionService {
    void requireAllowed(String email, String clientIp);
    void recordFailure(String email, String clientIp);
    void recordSuccess(String email);
}
