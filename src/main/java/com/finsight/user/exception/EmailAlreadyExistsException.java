package com.finsight.user.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Bu email zaten kullanılıyor: " + email);
    }
    
}  