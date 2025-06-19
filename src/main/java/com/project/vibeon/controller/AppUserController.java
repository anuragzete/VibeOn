package com.project.vibeon.controller;

import com.project.vibeon.dto.request.AppUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;

import com.project.vibeon.service.AppUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appUser")
public class AppUserController {
    @Autowired
   private AppUserService appUserService;

    @GetMapping("/getUserProfile")
    public ResponseEntity<AppUserResponse>getUserProfile(Authentication authentication){
         String email=authentication.getName();
        AppUserResponse appUserResponse=appUserService.getUserProfile(email);
        return ResponseEntity.ok(appUserResponse);

    }
    @PutMapping("/updateUserProfile")
    public ResponseEntity<AppUserResponse>updateUserProfile(@Valid @RequestBody AppUserRequest appUserRequest, Authentication authentication){
           String email=authentication.getName();
           AppUserResponse appUserResponse=appUserService.updateUserProfile(appUserRequest,email);
           return ResponseEntity.ok(appUserResponse);

    }
    @GetMapping("/getAllUsers")
    public ResponseEntity<?>getAllUser(@RequestParam(defaultValue = "0") int page,@RequestParam(defaultValue = "10") int size,Authentication authentication){
            String email=authentication.getName();
           return ResponseEntity.ok(appUserService.getAllUsers(page,size));
    }
    @PatchMapping("/updateUserRole/{userId}")
    public ResponseEntity<AppUserResponse>updateUserRole(@PathVariable Long userId, @RequestParam @NotBlank(message = "Role is required")@Pattern(regexp = "^(USER|ADMIN)$",message = "Role must be either USER OR ADMIN") String role, Authentication authentication){
        String email=authentication.getName();
        AppUserResponse appUserResponse=appUserService.updateUserRole(userId,role,email);
          return ResponseEntity.ok(appUserResponse);
    }

}
