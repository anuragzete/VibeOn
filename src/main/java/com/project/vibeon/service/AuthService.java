package com.project.vibeon.service;

import com.project.vibeon.dto.request.ForgotPasswordRequest;
import com.project.vibeon.dto.request.LoginUserRequest;
import com.project.vibeon.dto.request.RefreshTokenRequest;
import com.project.vibeon.dto.request.RegisterUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;
import com.project.vibeon.dto.response.MessageResponse;
import jakarta.validation.Valid;

public interface AuthService {
    MessageResponse registerUser( RegisterUserRequest registerUserRequest);

    AppUserResponse loginUserRequest( LoginUserRequest loginUserRequest);

    AppUserResponse refreshAccessToken( RefreshTokenRequest request);

    MessageResponse forgotPassword( ForgotPasswordRequest forgotPasswordRequest);
}
