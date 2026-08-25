package com.example.promptregistry.dto;

import lombok.Data;

@Data
public class TransferRequest {
    private String senderName;
    private double currentBalance;
    private String userInput;
}