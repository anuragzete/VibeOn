package com.project.vibeon.controller;

import com.project.vibeon.dto.request.ForgotPasswordRequest;
import com.project.vibeon.dto.request.LoginUserRequest;
import com.project.vibeon.dto.request.RefreshTokenRequest;
import com.project.vibeon.dto.request.RegisterUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    @PostMapping("/registerUser")
    public ResponseEntity<MessageResponse>registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest){
        MessageResponse response=authService.registerUser(registerUserRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @PostMapping("/login")
    public ResponseEntity<AppUserResponse>loginUser(@Valid @RequestBody LoginUserRequest loginUserRequest){
        AppUserResponse response=authService.loginUserRequest(loginUserRequest);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/refreshAccessToken")
    public ResponseEntity<AppUserResponse>refreshAccessToken(@Valid @RequestBody RefreshTokenRequest request){
           AppUserResponse appUserResponse=authService.refreshAccessToken(request);
           return ResponseEntity.ok(appUserResponse);
    }
    @PostMapping("/forgotPassword")
    public ResponseEntity<MessageResponse>forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest){
        MessageResponse messageResponse=authService.forgotPassword(forgotPasswordRequest);
        return ResponseEntity.ok(messageResponse);
    }
}
