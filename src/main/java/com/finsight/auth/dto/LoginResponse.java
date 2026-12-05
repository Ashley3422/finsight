package com.finsight.auth.dto;

// JWT gelene kadar geçici: sadece kim olduğunu dönüyoruz
public record LoginResponse(Long userId) {
}