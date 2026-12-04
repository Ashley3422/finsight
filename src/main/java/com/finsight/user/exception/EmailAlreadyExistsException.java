package com.finsight.user.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String message) {
        super("Bu email zaten kullanılıyor: " + message);
    }
    
}
