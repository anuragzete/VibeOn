package com.project.vibeon.dto.response;

import com.project.vibeon.entity.AppUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppUserResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String refreshToken;
    private String accessToken;

    public static AppUserResponse fromEntity(AppUser appUser,String accessToken,String refreshToken){
        AppUserResponse appUserResponse=new AppUserResponse();
        appUserResponse.setId(appUser.getId());
        appUserResponse.setEmail(appUser.getEmail());
        appUserResponse.setRole(appUser.getRole());
        appUserResponse.setName(appUser.getName());
        appUserResponse.setCreatedAt(appUser.getCreatedAt());
        appUserResponse.setUpdatedAt(appUser.getUpdatedAt());
        appUserResponse.setRefreshToken(refreshToken);
        appUserResponse.setAccessToken(accessToken);
        return  appUserResponse;
    }
}
