package com.campus.marketplace.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DarajaConfig {
    
    @Value("${payment.gateway.mpesa.consumer-key}")
    private String consumerKey;
    
    @Value("${payment.gateway.mpesa.consumer-secret}")
    private String consumerSecret;
    
    @Value("${payment.gateway.mpesa.short-code:174379}")
    private String shortCode;
    
    @Value("${payment.gateway.mpesa.passkey:bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919}")
    private String passkey;
    
    @Value("${payment.gateway.mpesa.initiator-password:}")
    private String initiatorPassword;
    
    @Value("${payment.gateway.mpesa.callback-url}")
    private String callbackUrl;
    
    @Value("${payment.gateway.mpesa.environment:sandbox}")
    private String environment;
    
    @Value("${payment.gateway.mpesa.base-url:https://sandbox.safaricom.co.ke}")
    private String baseUrl;
    
    public String getConsumerKey() { return consumerKey; }
    public String getConsumerSecret() { return consumerSecret; }
    public String getShortCode() { return shortCode; }
    public String getPasskey() { return passkey; }
    public String getInitiatorPassword() { return initiatorPassword; }
    public String getCallbackUrl() { return callbackUrl; }
    public String getEnvironment() { return environment; }
    public String getBaseUrl() { return baseUrl; }
}