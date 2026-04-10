package com.roomify.authentication_api.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.auth")
public class AppAuthProperties {

    private Duration refreshTokenTtl = Duration.ofDays(14);
    private Duration emailVerificationTtl = Duration.ofHours(24);
    private Duration passwordResetTtl = Duration.ofMinutes(30);
    private Duration otpTtl = Duration.ofMinutes(5);
    private boolean exposeDebugOtp = false;
    private String kafkaAuthTopic = "auth.events";

    public Duration getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(Duration refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public Duration getEmailVerificationTtl() {
        return emailVerificationTtl;
    }

    public void setEmailVerificationTtl(Duration emailVerificationTtl) {
        this.emailVerificationTtl = emailVerificationTtl;
    }

    public Duration getPasswordResetTtl() {
        return passwordResetTtl;
    }

    public void setPasswordResetTtl(Duration passwordResetTtl) {
        this.passwordResetTtl = passwordResetTtl;
    }

    public Duration getOtpTtl() {
        return otpTtl;
    }

    public void setOtpTtl(Duration otpTtl) {
        this.otpTtl = otpTtl;
    }

    public boolean isExposeDebugOtp() {
        return exposeDebugOtp;
    }

    public void setExposeDebugOtp(boolean exposeDebugOtp) {
        this.exposeDebugOtp = exposeDebugOtp;
    }

    public String getKafkaAuthTopic() {
        return kafkaAuthTopic;
    }

    public void setKafkaAuthTopic(String kafkaAuthTopic) {
        this.kafkaAuthTopic = kafkaAuthTopic;
    }
}
