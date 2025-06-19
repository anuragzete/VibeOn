package com.project.vibeon.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private LocalDateTime timeStamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<String> errors;

    public ErrorResponse(LocalDateTime timeStamp,int status,String error,String message,String path){
        this.timeStamp=timeStamp;
        this.status=status;
        this.error=error;
        this.message=message;
        this.path=path;
    }
}
