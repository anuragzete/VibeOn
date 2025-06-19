package com.project.vibeon.dto.response;

import com.project.vibeon.entity.PlayList;
import com.project.vibeon.entity.PlayListSong;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayListWithSongResponse {
    private Long id;
    private String name;
    private String description;
    private boolean isPublic;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long appUserId;
    private String appUserName;
    private Integer songCount;
    private List<SongInPlayListResponse> songs;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SongInPlayListResponse{
          private Long songId;
          private String title;
          private String artist;
          private String songUrl;
          private String imageUrl;
          private Integer position;
          private LocalDateTime addedAt;
    }

    public static PlayListWithSongResponse fronEntity(PlayList playList, List<PlayListSong>playListSongs,String baseUrl){
         PlayListWithSongResponse playListWithSongResponse=new PlayListWithSongResponse();
         playListWithSongResponse.setId(playList.getId());
         playListWithSongResponse.setName(playList.getName());
         playListWithSongResponse.setImageUrl(playList.getImageUrl());
         playListWithSongResponse.setAppUserId(playList.getAppUser().getId());
         playListWithSongResponse.setAppUserName(playList.getAppUser().getName());
         playListWithSongResponse.setCreatedAt(playList.getCreatedAt());
         playListWithSongResponse.setUpdatedAt(playList.getUpdatedAt());
         playListWithSongResponse.setSongCount(playListSongs.size());
         List<SongInPlayListResponse>songs=playListSongs.stream().map((ps)->{
             SongInPlayListResponse songResponse=new SongInPlayListResponse();
             songResponse.setSongId(ps.getSong().getId());
             songResponse.setImageUrl(ps.getSong().getImageUrl() !=null ? baseUrl+ps.getSong().getSongUrl():null);
             songResponse.setTitle(ps.getSong().getTitle());
             songResponse.setArtist(ps.getSong().getArtist());
             songResponse.setPosition(ps.getPosition());
             songResponse.setAddedAt(ps.getAddedAt());
             songResponse.setSongUrl(ps.getSong().getSongUrl()!=null ?baseUrl+ps.getSong().getSongUrl():null);

             return songResponse;
         }).collect(Collectors.toList());
         playListWithSongResponse.setSongs(songs);
         return playListWithSongResponse;
    }

}
