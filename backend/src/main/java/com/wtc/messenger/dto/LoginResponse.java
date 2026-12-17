package com.wtc.messenger.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String role;        // "ADMIN_CRM" ou "CLIENTE"
    private String customerId;  // ID do MongoDB se for cliente, null se for admin
}