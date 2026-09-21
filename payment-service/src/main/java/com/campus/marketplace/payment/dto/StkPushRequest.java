package com.campus.marketplace.payment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class StkPushRequest {
    
    @JsonProperty("BusinessShortCode")
    private String businessShortCode;
    
    @JsonProperty("Password")
    private String password;
    
    @JsonProperty("Timestamp")
    private String timestamp;
    
    @JsonProperty("TransactionType")
    private String transactionType = "CustomerPayBillOnline";
    
    @JsonProperty("Amount")
    private String amount;
    
    @JsonProperty("PartyA")
    private String partyA;
    
    @JsonProperty("PartyB")
    private String partyB;
    
    @JsonProperty("PhoneNumber")
    private String phoneNumber;
    
    @JsonProperty("CallBackURL")
    private String callBackURL;
    
    @JsonProperty("AccountReference")
    private String accountReference;
    
    @JsonProperty("TransactionDesc")
    private String transactionDesc = "Payment for order";
    
    public StkPushRequest() {}
    
    public StkPushRequest(String businessShortCode, String password, String timestamp, 
                         String amount, String phoneNumber, String callBackURL, 
                         String accountReference) {
        this.businessShortCode = businessShortCode;
        this.password = password;
        this.timestamp = timestamp;
        this.amount = amount;
        this.phoneNumber = phoneNumber;
        this.partyA = phoneNumber;
        this.partyB = businessShortCode;
        this.callBackURL = callBackURL;
        this.accountReference = accountReference;
    }
    
    public String getBusinessShortCode() { return businessShortCode; }
    public void setBusinessShortCode(String businessShortCode) { this.businessShortCode = businessShortCode; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    
    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
    
    public String getPartyA() { return partyA; }
    public void setPartyA(String partyA) { this.partyA = partyA; }
    
    public String getPartyB() { return partyB; }
    public void setPartyB(String partyB) { this.partyB = partyB; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getCallBackURL() { return callBackURL; }
    public void setCallBackURL(String callBackURL) { this.callBackURL = callBackURL; }
    
    public String getAccountReference() { return accountReference; }
    public void setAccountReference(String accountReference) { this.accountReference = accountReference; }
    
    public String getTransactionDesc() { return transactionDesc; }
    public void setTransactionDesc(String transactionDesc) { this.transactionDesc = transactionDesc; }
}