package com.project.vibeon.service;

import com.project.vibeon.dto.request.AppUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public interface AppUserService {
    AppUserResponse getUserProfile(String email);

    AppUserResponse updateUserProfile(AppUserRequest appUserRequest, String email);

    PaginatedResponse<AppUserResponse>getAllUsers(int page, int size);

    AppUserResponse updateUserRole(Long userId,String role,String email);
}
