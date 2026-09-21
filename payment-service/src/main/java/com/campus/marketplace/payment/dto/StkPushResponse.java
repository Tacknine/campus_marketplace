package com.campus.marketplace.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StkPushResponse {
    
    @JsonProperty("MerchantRequestID")
    private String merchantRequestID;
    
    @JsonProperty("CheckoutRequestID")
    private String checkoutRequestID;
    
    @JsonProperty("ResponseCode")
    private String responseCode;
    
    @JsonProperty("ResponseDescription")
    private String responseDescription;
    
    @JsonProperty("CustomerMessage")
    private String customerMessage;
    
    // Getters
    public String getMerchantRequestID() { return merchantRequestID; }
    public String getCheckoutRequestID() { return checkoutRequestID; }
    public String getResponseCode() { return responseCode; }
    public String getResponseDescription() { return responseDescription; }
    public String getCustomerMessage() { return customerMessage; }
    
    // Setters
    public void setMerchantRequestID(String merchantRequestID) { this.merchantRequestID = merchantRequestID; }
    public void setCheckoutRequestID(String checkoutRequestID) { this.checkoutRequestID = checkoutRequestID; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }
    public void setResponseDescription(String responseDescription) { this.responseDescription = responseDescription; }
    public void setCustomerMessage(String customerMessage) { this.customerMessage = customerMessage; }
}