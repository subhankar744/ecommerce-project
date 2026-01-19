package com.ecommerce.mockpayment.model;

import java.math.BigDecimal;

public class PaymentRequest {
    private String paymentId;
    private String orderId;
    private BigDecimal amount;
    private String webhookUrl;

    public PaymentRequest() {}

    public PaymentRequest(String paymentId, String orderId, BigDecimal amount, String webhookUrl) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.webhookUrl = webhookUrl;
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    @Override
    public String toString() {
        return "PaymentRequest{paymentId='" + paymentId + "', orderId='" + orderId + "', amount=" + amount + ", webhookUrl='" + webhookUrl + "'}";
    }
}
