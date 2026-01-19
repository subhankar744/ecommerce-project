package com.ecommerce.backend.dto;

public class PaymentWebhookRequest {

    private String paymentId;
    private String externalPaymentId;
    private String status;
    private String orderId;

    public PaymentWebhookRequest() {}

    public PaymentWebhookRequest(String paymentId, String externalPaymentId, String status, String orderId) {
        this.paymentId = paymentId;
        this.externalPaymentId = externalPaymentId;
        this.status = status;
        this.orderId = orderId;
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getExternalPaymentId() { return externalPaymentId; }
    public void setExternalPaymentId(String externalPaymentId) { this.externalPaymentId = externalPaymentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    @Override
    public String toString() {
        return "PaymentWebhookRequest{paymentId='" + paymentId + "', externalPaymentId='" + externalPaymentId + "', status='" + status + "', orderId='" + orderId + "'}";
    }
}
