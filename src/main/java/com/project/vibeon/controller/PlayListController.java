package com.project.vibeon.controller;

import com.project.vibeon.dto.request.PlaylistRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.dto.response.PlayListResponse;
import com.project.vibeon.dto.response.PlayListWithSongResponse;
import com.project.vibeon.service.PlaylistService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/playlist")
@Validated
public class PlayListController {
   @Autowired
   private PlaylistService playlistService;
   @PostMapping("/createPlayList")
    public ResponseEntity<PlayListResponse>createPlaylist(
           @RequestParam(value = "name") @NotBlank(message = "playlist name is required") @Size(max=100,message = "playlist name must not exceed 100 characters")String name,
           @RequestParam(value = "description",required = false) @Size(max =500,message = "description must not exceed 500 characters") String description,
           @RequestParam(value="isPublic",defaultValue ="false") Boolean isPublic,
           @RequestParam(value="imageFile",required = true)MultipartFile imageFile,
           Authentication authentication
       ){
             String email=authentication.getName();
       PlaylistRequest playlistRequest=new PlaylistRequest(name, description, isPublic);
       PlayListResponse playListResponse=playlistService.createPlaylist(playlistRequest,imageFile,email);
       return new ResponseEntity<>(playListResponse,HttpStatus.CREATED);
        }
      @PatchMapping("/updatePlaylistPrivacy/{id}")
     public ResponseEntity<PlayListResponse>updatePlaylistPirvacy(
          @PathVariable Long id,
          @RequestParam("isPublic") boolean isPublic,
          Authentication authentication
      ){
       String email=authentication.getName();
       PlayListResponse playListResponse=playlistService.updatePlaylistPrivacy(id,isPublic,email);
       return ResponseEntity.ok(playListResponse);
      }
      @PostMapping("/addSongToPlayList/{playlistId}")
      public ResponseEntity<MessageResponse> addSongToPlaylist(
        @PathVariable Long playlistId,
        @RequestParam("songId")Long songId,
        Authentication authentication
      ){
           String email=authentication.getName();
           MessageResponse messageResponse=playlistService.addSongToPlaylist(playlistId,songId,email);
           return ResponseEntity.ok(messageResponse);
      }
      @DeleteMapping("/removeSongFromPlaylsit/{playlistId}")
    public ResponseEntity<MessageResponse>removeSongFromPlaylist(
            @PathVariable Long playlistId,
            @RequestParam("songId") Long songId,
            Authentication authentication
      ){
                String email=authentication.getName();
                MessageResponse messageResponse=playlistService.removeSongFromPlaylist(playlistId,songId,email);
                return ResponseEntity.ok(messageResponse);
      }
    @PatchMapping("/reorderSongInPlaylist/{playlistId}")
    public ResponseEntity<MessageResponse>reorderSongInPlaylist(
            @PathVariable Long playlistId,
            @RequestParam("songId") Long songId,
            @RequestParam("newPosition") Integer newPosition,
            Authentication authentication
    ){
       String email=authentication.getName();
       MessageResponse messageResponse=playlistService.reorderSongInPlaylist(playlistId,songId,newPosition,email);
       return ResponseEntity.ok(messageResponse);
    }
    @GetMapping("/getAllPubliclist")
    public ResponseEntity<?>getAllPubliclist(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10")int size,
            @RequestParam(required = false) String search
    ){
           return ResponseEntity.ok(playlistService.getAllPublicPlaylists(page,size,search));

    }
    @GetMapping("/getMyPlaylists")
    public ResponseEntity<?>getMyPlayList(
@RequestParam(defaultValue = "0") int page,
@RequestParam(defaultValue = "10") int size,
@RequestParam("search")String search,
Authentication authentication
    ){
         if(authentication==null){
             return ResponseEntity.status(401).body("authentication required");
         }
            String email=authentication.getName();
        PaginatedResponse<PlayListResponse>response=playlistService.getMyPlaylists(email,page,size,search);
         return ResponseEntity.ok(response);
    }
    @GetMapping("/getPlaylistWithSongs/{playlistId}")
    public ResponseEntity<?>getPlaylistWithSongs(
            @PathVariable Long playlistId,
            Authentication authentication
    ){
       String email=authentication.getName();
        PlayListWithSongResponse playListWithSongResponse=playlistService.getPlaylistWithSongs(playlistId,email);
        return ResponseEntity.ok(playListWithSongResponse);
    }
    @DeleteMapping("/detePlaylist/{playlistId}")
    public ResponseEntity<MessageResponse>deletePlaylist(
            @PathVariable Long playlistId,
            Authentication authentication
    ){
            String email= authentication.getName();
        MessageResponse messageResponse=playlistService.deletePlaylist(playlistId,email);
        return ResponseEntity.ok(messageResponse);
    }
}
