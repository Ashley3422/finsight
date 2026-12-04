package com.finsight.auth.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotNull 
    @Size (min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    String firstName,
    
    @Size (min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    String lastName,
    @Size (min = 1, max = 255, message = "Email must be between 1 and 255 characters")
   @NotNull String email,
    @Size (min = 15, max = 72, message = "Password must be between 15 and 72 characters")
    @NotNull 
    String password) {
        @Override 
        public String toString() {
            return "RegisterRequest{" +
                    "firstName='" + firstName + '\'' +
                    ", lastName='" + lastName + '\'' +
                    ", email='" + email + '\'' +
                    ", password='[****************]'" +
                    '}';
        }
}