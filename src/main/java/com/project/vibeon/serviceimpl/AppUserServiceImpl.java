package com.project.vibeon.serviceimpl;

import com.project.vibeon.dto.request.AppUserRequest;
import com.project.vibeon.dto.response.AppUserResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.entity.AppUser;
import com.project.vibeon.repository.AppUserRepo;
import com.project.vibeon.service.AppUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppUserServiceImpl implements AppUserService {
    @Autowired
    AppUserRepo appUserRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Override
    public AppUserResponse getUserProfile(String email) {
        AppUser appUser=appUserRepo.findByEmail(email).orElseThrow(()->new RuntimeException("user not found"));
         return AppUserResponse.fromEntity(appUser,null,null);
    }

    @Override
    public AppUserResponse updateUserProfile(AppUserRequest appUserRequest, String email) {
           AppUser appUser=appUserRepo.findByEmail(email).orElseThrow(()->new RuntimeException("User not found"));
           if(appUserRequest.getName()!=null && !appUserRequest.getName().trim().isEmpty()){
               appUser.setName(appUserRequest.getName().trim());
           }
           if(appUserRequest.getPassword()!=null && !appUserRequest.getPassword().trim().isEmpty()){
                if(appUserRequest.getOldPassword()==null || appUserRequest.getOldPassword().trim().isEmpty()){
                    throw new RuntimeException("Old password is required to update password");
                }
                if(!passwordEncoder.matches(appUserRequest.getOldPassword(),appUser.getPassword())){
                    throw new RuntimeException("Old password is incorrect");
                }
                appUser.setPassword(passwordEncoder.encode(appUserRequest.getPassword()));
           }
        AppUser updatedUser=appUserRepo.save(appUser);
         return AppUserResponse.fromEntity(updatedUser,null,null);

    }

    @Override
    public PaginatedResponse<AppUserResponse> getAllUsers(int page, int size) {
        Pageable pageable=PageRequest.of(page,size);
             Page<AppUser>userPage=appUserRepo.findAll(pageable);
                  List<AppUserResponse> appUserResponseList= (List<AppUserResponse>) userPage.stream().map(appUser -> AppUserResponse.fromEntity(appUser,null,null)).collect(Collectors.toList());
                  return new PaginatedResponse<>(appUserResponseList,userPage.getNumber(),userPage.getSize(),userPage.getTotalPages(),userPage.isLast(),userPage.isFirst());
    }

    @Override
    public AppUserResponse updateUserRole(Long userId, String role,String email) {
                 AppUser adminUser= appUserRepo.findByEmail(email).orElseThrow(()->new RuntimeException("User not found"));
                 if(!"ADMIN".equals(adminUser.getRole())){
                     throw new RuntimeException("Only admin can update user roles");

                 }
                 AppUser appUser=appUserRepo.findById(userId).orElseThrow(()->new RuntimeException("User is not found"));
                 String normalizedUserRole=role.trim().toUpperCase();
                 appUser.setRole(role);
                 AppUser updatedUser=appUserRepo.save(appUser);
                 return AppUserResponse.fromEntity(appUser,null,null);
    }
}
