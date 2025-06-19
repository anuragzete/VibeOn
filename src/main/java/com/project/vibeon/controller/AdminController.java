package com.project.vibeon.controller;

import com.project.vibeon.dto.request.SongRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.SongResponse;
import com.project.vibeon.service.SongService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private SongService songService;

      @PostMapping("/addSong")
       public ResponseEntity<SongResponse>addSong(@RequestParam("title") @NotBlank(message = "title is required")@Size(max=100,message = "title must not exceed 100 characters")String title, @RequestParam("artist") @NotBlank(message = "artist should not be blank") @Size(max = 100,message = "artist must not exceed 100 characters") String artist, @RequestParam("songFile") @NotNull(message = "songFile is required")MultipartFile songFile, @RequestParam(value = "imageFile",required = true) MultipartFile imageFile, Authentication authentication){
             String email=authentication.getName();
          SongRequest songRequest=new SongRequest(title,artist);
             SongResponse songResponse=songService.addSong(songRequest,songFile,imageFile,email);
             return new ResponseEntity<>(songResponse, HttpStatus.CREATED);

      }
      @GetMapping("/getAllSongs")
    public ResponseEntity<?>getAllSong(
            @RequestParam(required = false)Long userId,
            @RequestParam(defaultValue = "0")int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false)String search
      ){
          return ResponseEntity.ok(songService.getAllSongs(userId,page,size,search));

      }
      @GetMapping("/getSongById/{id}")
    public ResponseEntity<SongResponse> getSongById(@PathVariable Long id){
        SongResponse songResponse=songService.getSongById(id) ;
        return ResponseEntity.ok(songResponse);
      }
      @PutMapping("/updateSong/{id}")
    public ResponseEntity<SongResponse>updateSong(
            @PathVariable Long id,
            @RequestParam("title") @NotBlank(message = "title is required")@Size(max=100,message = "title must not exceed 100 characters")String title, @RequestParam("artist") @NotBlank(message = "artist should not be blank") @Size(max = 100,message = "artist must not exceed 100 characters") String artist, @RequestParam("songFile") @NotNull(message = "songFile is required")MultipartFile songFile, @RequestParam(value = "imageFile",required = true) MultipartFile imageFile, Authentication authentication
      ){
              String email=authentication.getName();
              SongRequest songRequest=new SongRequest(title,artist);
            SongResponse songResponse=songService.updateSong(id,songRequest,songFile,imageFile,email);
            return ResponseEntity.ok(songResponse);
      }
      @DeleteMapping("/deleteSong/{id}")
      public ResponseEntity<MessageResponse>deleteSong(@PathVariable Long id,Authentication authentication){
          String email=authentication.getName();
             MessageResponse response=songService.deleteSong(id,email);
             return ResponseEntity.ok(response);
      }
}
