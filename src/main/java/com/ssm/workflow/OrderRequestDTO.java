package com.ssm.workflow;

public record OrderRequestDTO(String orderId, String customerName, String amount, String status, String product, int quantity) {
}
