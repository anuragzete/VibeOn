package com.project.vibeon.dto.response;

import com.project.vibeon.entity.Song;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SongResponse {
    private Long id;
    private String title;
    private String artist;
    private String songUrl;
    private String imageUrl;
    private LocalDateTime createdAt;
    private Long appUserId;
    private String appUserName;

    public static SongResponse fromEntity(Song song,String baseUrl){
        SongResponse songResponse=new SongResponse();
        songResponse.setId(song.getId());
        songResponse.setImageUrl(song.getImageUrl()!=null ?baseUrl+song.getImageUrl():null);
        songResponse.setAppUserId(song.getAppUser().getId());
        songResponse.setSongUrl(song.getSongUrl()!=null ?baseUrl+song.getSongUrl():null);
        songResponse.setArtist(song.getArtist());
        songResponse.setCreatedAt(song.getCreatedAt());
        songResponse.setAppUserName(song.getAppUser().getName());
        songResponse.setTitle(song.getTitle());
        return songResponse;
    }

}
