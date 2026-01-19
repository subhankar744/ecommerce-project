package com.ecommerce.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class OrderRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    public OrderRequest() {}

    public OrderRequest(String userId) {
        this.userId = userId;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
