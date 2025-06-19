package com.project.vibeon.serviceimpl;

import com.project.vibeon.dto.request.ForgotPasswordRequest;
import com.project.vibeon.dto.request.LoginUserRequest;
import com.project.vibeon.dto.request.RefreshTokenRequest;
import com.project.vibeon.dto.request.RegisterUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.entity.AppUser;
import com.project.vibeon.exception.*;
import com.project.vibeon.repository.AppUserRepo;
import com.project.vibeon.service.AppUserService;
import com.project.vibeon.service.AuthService;
import com.project.vibeon.service.EmailService;
import com.project.vibeon.util.JwtUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.SecureRandom;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private AppUserRepo appUserRepo;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;
    @Override
    public MessageResponse registerUser(RegisterUserRequest registerUserRequest) {
         if(appUserRepo.existsByEmail(registerUserRequest.getEmail())){
            throw new EmailAlreadyExistsException("Email already exists");
        }
       String tempPassword=generateTemporaryPassword();
        AppUser appUser=new AppUser();
        appUser.setName(registerUserRequest.getName());
         appUser.setEmail(registerUserRequest.getEmail());
        appUser.setPassword(passwordEncoder.encode(tempPassword));
        appUser.setRole(registerUserRequest.getRole());
        appUserRepo.save(appUser);
        emailService.sendWelcomeEmail(appUser.getEmail(),appUser.getName(),tempPassword);

        return new MessageResponse("Account created successfully.A temporary password has been created to your email");
    }

    @Override
    public AppUserResponse loginUserRequest(LoginUserRequest loginUserRequest) {
        AppUser appUser=appUserRepo.findByEmail(loginUserRequest.getEmail()).orElseThrow(()->new InvalidCredentialException("Invalid email or password"));
        if(!passwordEncoder.matches(loginUserRequest.getPassword(),appUser.getPassword())){
            System.out.println("Raw: " + loginUserRequest.getPassword());
            System.out.println("Encoded: " + appUser.getPassword());
            System.out.println("Matches: " + passwordEncoder.matches(loginUserRequest.getPassword(), appUser.getPassword()));
            throw new InvalidCredentialException("Invalid email or password");

        }
        String accessToken=jwtUtil.generateAccessToken(appUser.getId(),appUser.getName(),appUser.getEmail(),appUser.getRole());
        String refreshToken= jwtUtil.generateRefreshToken(appUser.getId(),appUser.getEmail());
        appUser.setRefreshToken(refreshToken);
        appUserRepo.save(appUser);
         return AppUserResponse.fromEntity(appUser,accessToken,refreshToken);

    }

    @Override
    public AppUserResponse refreshAccessToken(RefreshTokenRequest request) {
        String refreshToken=request.getRefreshToken();
        String email=jwtUtil.extractEmail(refreshToken);
        if(!jwtUtil.isRefreshToken(refreshToken)){
            throw new InvalidTokenException("Invalid token type");
        }
        AppUser appUser=appUserRepo.findByRefreshToken(refreshToken).orElseThrow(()->new InvalidTokenException("Invalid refresh token"));
        if(!jwtUtil.validateToken(refreshToken,email)){
            throw new TokenExpiredException("Refresh token expired or invalid");
        }
        String accessToken=jwtUtil.generateAccessToken(appUser.getId(),appUser.getName(),appUser.getEmail(),appUser.getRole());
        return AppUserResponse.fromEntity(appUser,accessToken,refreshToken);

    }

    @Override
    public MessageResponse forgotPassword(ForgotPasswordRequest forgotPasswordRequest) {
        AppUser appUser=appUserRepo.findByEmail(forgotPasswordRequest.getEmail()).orElseThrow(()->new ResourceNotFoundException("user not found with email: "+forgotPasswordRequest.getEmail()));
        String tempPassword=generateTemporaryPassword();
        appUser.setPassword(passwordEncoder.encode(tempPassword));
        appUserRepo.save(appUser);
        emailService.sendCredentialEmail(appUser.getEmail(),appUser.getName(),tempPassword);
        return new MessageResponse("Temporary password has been send to your email");
    }

    private String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                + "abcdefghijklmnopqrstuvwxyz"
                + "0123456789"
                + "!@#$%^&*()-_=+";
        SecureRandom random=new SecureRandom();
        StringBuilder password=new StringBuilder(10);
        for(int i=0;i<10;i++){
            password.append(chars.charAt(random.nextInt(chars.length())));
        }

        return password.toString();
    }

}
