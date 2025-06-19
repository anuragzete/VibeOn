package com.project.vibeon.exception;

public class InvalidTokenException extends  RuntimeException {
    public InvalidTokenException(String message){
        super(message);
    }
}
