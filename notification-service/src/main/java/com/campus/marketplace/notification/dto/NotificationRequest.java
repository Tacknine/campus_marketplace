package com.campus.marketplace.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;

public record NotificationRequest(
        @NotNull @Positive Long userId,
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 2000) String message,
        @NotBlank @Size(max = 30) String type,
        @Email String recipientEmail,
        boolean sendEmail
) {
    @AssertTrue(message = "recipientEmail is required when sendEmail is true")
    public boolean isRecipientEmailValid() {
        return !sendEmail || (recipientEmail != null && !recipientEmail.isBlank());
    }
}
