package com.project.vibeon.exception;

import com.project.vibeon.dto.response.ErrorResponse;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.time.LocalDateTime;
import java.util.List;


@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger= (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler({ClientAbortException.class, AsyncRequestNotUsableException.class})
    public void handleClientAbortException(Exception ex, WebRequest webRequest){
        logger.debug("client disconnected during file streaming:");
    }
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<com.project.vibeon.dto.response.ErrorResponse> handleEmailAlreadyExistException(EmailAlreadyExistsException ex, WebRequest webRequest){
        return buildErrorResponse(ex, HttpStatus.CONFLICT,webRequest);
    }

    private ResponseEntity<com.project.vibeon.dto.response.ErrorResponse> buildErrorResponse(Exception ex, HttpStatus httpStatus, WebRequest webRequest) {
        com.project.vibeon.dto.response.ErrorResponse errorResponse=new com.project.vibeon.dto.response.ErrorResponse(LocalDateTime.now(),httpStatus.value(),httpStatus.getReasonPhrase(),ex.getMessage(),getPath(webRequest));
        return ResponseEntity.status(httpStatus).body(errorResponse);
    }
    private String getPath(WebRequest webRequest){
       return webRequest.getDescription(false).replace("uri=","");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<com.project.vibeon.dto.response.ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest webRequest){
        return buildErrorResponse(ex,HttpStatus.NOT_FOUND,webRequest);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<com.project.vibeon.dto.response.ErrorResponse>handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, WebRequest request){
        List<String> errors=ex.getBindingResult().getFieldErrors().stream().map(error->error.getField()+":"+error.getDefaultMessage()).toList();
        com.project.vibeon.dto.response.ErrorResponse errorResponse=new com.project.vibeon.dto.response.ErrorResponse(
                LocalDateTime.now(),HttpStatus.BAD_REQUEST.value(),HttpStatus.BAD_REQUEST.getReasonPhrase(),"validation faild",getPath(request)
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( errorResponse);
    }
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<com.project.vibeon.dto.response.ErrorResponse>handleRuntimeException(RuntimeException ex, WebRequest request){
        logger.error("runtime exception occurred:{}",ex.getMessage());
        return buildErrorResponse(ex,HttpStatus.UNAUTHORIZED,request);
    }
    @ExceptionHandler({InvalidCredentialException.class,InvalidTokenException.class, TokenExpiredException.class})
    public ResponseEntity<com.project.vibeon.dto.response.ErrorResponse>handleUnauthorizedException(RuntimeException ex, WebRequest webRequest){
        return buildErrorResponse(ex,HttpStatus.UNAUTHORIZED,webRequest);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse>handleGenaralException(Exception ex, WebRequest webRequest){
        logger.error("unexpected error occurred",ex.getMessage(),ex);
        return buildErrorResponse(ex,HttpStatus.INTERNAL_SERVER_ERROR,webRequest);
    }




}

