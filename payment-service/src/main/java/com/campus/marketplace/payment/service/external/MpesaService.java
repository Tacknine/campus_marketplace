package com.campus.marketplace.payment.service.external;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.campus.marketplace.payment.config.DarajaConfig;
import com.campus.marketplace.payment.dto.StkPushRequest;
import com.campus.marketplace.payment.dto.StkPushResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class MpesaService {

    private static final Logger logger = LoggerFactory.getLogger(MpesaService.class);
    
    private final DarajaConfig darajaConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public MpesaService(DarajaConfig darajaConfig, RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.darajaConfig = darajaConfig;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Get OAuth access token from Safaricom
     */
    public String getAccessToken() {
        requireConfiguration();
        String url = darajaConfig.getBaseUrl() + "/oauth/v1/generate?grant_type=client_credentials";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(darajaConfig.getConsumerKey(), darajaConfig.getConsumerSecret());
        headers.setAccept(java.util.Collections.singletonList(MediaType.APPLICATION_JSON));
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        try {
            logger.info("🔍 Requesting Access Token from: {}", url);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class
            );
            
            String responseBody = response.getBody();
            
            logger.info("📡 Access Token Response - Status: {}, Body: {}", 
                response.getStatusCode(), responseBody);
            
            if (responseBody != null && response.getStatusCode() == HttpStatus.OK) {
                return extractAccessToken(responseBody);
            } else {
                throw new RuntimeException("Failed to get access token. Status: " + 
                    response.getStatusCode() + ", Response: " + responseBody);
            }
        } catch (HttpClientErrorException e) {
            logger.error("M-Pesa OAuth rejected the configured credentials: status={}, response={}",
                e.getStatusCode(), e.getResponseBodyAsString());
            throw new IllegalStateException(
                "M-Pesa OAuth rejected the consumer key/secret. Generate fresh sandbox credentials and update MPESA_CONSUMER_KEY and MPESA_CONSUMER_SECRET.",
                e);
        } catch (Exception e) {
            logger.error("❌ Error getting access token: {}", e.getMessage());
            throw new RuntimeException("Error getting access token: " + e.getMessage(), e);
        }
    }

    /**
     * Initiate STK Push payment
     */
    public StkPushResponse stkPush(String phoneNumber, java.math.BigDecimal amount) {
        try {
            logger.info("📱 Initiating STK Push - Phone: {}, Amount: {}", phoneNumber, amount);
            
            if (amount == null || amount.signum() <= 0) {
                throw new IllegalArgumentException("M-Pesa amount must be greater than zero");
            }
            String formattedPhone = formatPhoneNumber(phoneNumber);
            String timestamp = generateTimestamp();
            String password = generatePassword(timestamp);
            
            StkPushRequest request = new StkPushRequest(
                darajaConfig.getShortCode(),
                password,
                timestamp,
                amount.toString(),
                formattedPhone,
                darajaConfig.getCallbackUrl(),
                "OrderPayment"
            );
            
            String accessToken = getAccessToken();
            logger.info("✅ Access token obtained successfully");
            
            String url = darajaConfig.getBaseUrl() + "/mpesa/stkpush/v1/processrequest";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + accessToken);
            
            String requestJson = objectMapper.writeValueAsString(request);
            logger.debug("Request JSON: {}", requestJson);
            
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, String.class
            );
            
            logger.info("📡 STK Push Response - Status: {}, Body: {}", 
                response.getStatusCode(), response.getBody());
            
            return parseStkPushResponse(response);
            
        } catch (Exception e) {
            logger.error("❌ STK Push failed: {}", e.getMessage());
            throw new RuntimeException("Failed to initiate STK Push: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extract access token from JSON response
     */
    private String extractAccessToken(String responseBody) {
        try {
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            JsonNode accessToken = jsonNode.get("access_token");
            if (accessToken == null || accessToken.asText().isBlank()) {
                throw new IllegalArgumentException("access_token is missing");
            }
            String token = accessToken.asText();
            logger.info("✅ Access token received: {}...", token.substring(0, 20));
            return token;
        } catch (Exception e) {
            logger.warn("⚠️ JSON parsing failed, trying regex fallback...");
            try {
                String token = responseBody.split("\"access_token\"\\s*:\\s*\"")[1].split("\"")[0];
                logger.info("✅ Access token received (fallback): {}...", token.substring(0, 20));
                return token;
            } catch (Exception ex) {
                throw new RuntimeException("Failed to extract access token from: " + responseBody, ex);
            }
        }
    }
    
    /**
     * Parse STK Push response
     */
    private StkPushResponse parseStkPushResponse(ResponseEntity<String> response) {
        String responseBody = response.getBody();
        
        if (response.getStatusCode() == HttpStatus.BAD_REQUEST && 
            responseBody != null && 
            responseBody.contains("credential")) {
            throw new RuntimeException("CREDENTIALS EXPIRED! Get new sandbox credentials from: https://developer.safaricom.co.ke/");
        }
        
        if (responseBody == null || responseBody.isEmpty()) {
            throw new RuntimeException("Empty response from M-Pesa");
        }
        
        try {
            return objectMapper.readValue(responseBody, StkPushResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse STK Push response: " + responseBody, e);
        }
    }
    
    /**
     * Generate password for STK Push
     */
    private String generatePassword(String timestamp) {
        String passwordStr = darajaConfig.getShortCode() + 
                            darajaConfig.getPasskey() + 
                            timestamp;
        return Base64.getEncoder().encodeToString(passwordStr.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Generate timestamp for STK Push
     */
    private String generateTimestamp() {
        return LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }
    
    /**
     * Get encoded credentials for OAuth
     */
    private String getEncodedCredentials() {
        String appKeySecret = darajaConfig.getConsumerKey() + ":" + darajaConfig.getConsumerSecret();
        return Base64.getEncoder().encodeToString(appKeySecret.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Format phone number to international format
     */
    private String formatPhoneNumber(String phoneNumber) {
        String cleaned = phoneNumber.replaceAll("\\s+", "")
                                   .replace("-", "")
                                   .replace("+", "");
        
        if (cleaned.startsWith("0")) {
            return "254" + cleaned.substring(1);
        } else if (cleaned.startsWith("7") || cleaned.startsWith("1")) {
            return "254" + cleaned;
        } else if (cleaned.startsWith("254")) {
            return cleaned;
        }
        throw new IllegalArgumentException("Phone number must be a Kenyan mobile number");
    }

    private void requireConfiguration() {
        if (isBlank(darajaConfig.getConsumerKey())
                || isBlank(darajaConfig.getConsumerSecret())
                || isBlank(darajaConfig.getPasskey())
                || isBlank(darajaConfig.getCallbackUrl())) {
            throw new IllegalStateException("M-Pesa is not configured. Set MPESA_CONSUMER_KEY, MPESA_CONSUMER_SECRET, MPESA_PASSKEY, and MPESA_CALLBACK_URL.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
