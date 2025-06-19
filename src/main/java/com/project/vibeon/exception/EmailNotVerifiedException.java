package com.project.vibeon.exception;

public class EmailNotVerifiedException extends RuntimeException{
     public EmailNotVerifiedException(String message){
          super(message);
     }
}
