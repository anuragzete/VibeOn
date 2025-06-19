package com.project.vibeon.dto.response;

import com.project.vibeon.entity.PlayList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayListResponse {
    private Long id;
    private String name;
    private String description;
    private Boolean isPublic;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long appUserId;
    private String appUserName;

    public static PlayListResponse fromEntity(PlayList playList,String baseUrl){
        PlayListResponse playListResponse=new PlayListResponse();
        playListResponse.setId(playList.getId());
        playListResponse.setName(playList.getName());
        playListResponse.setDescription(playList.getDescription());
        playListResponse.setAppUserId(playList.getAppUser().getId());
        playListResponse.setCreatedAt(playList.getCreatedAt());
        playListResponse.setUpdatedAt(playList.getUpdatedAt());
        playListResponse.setImageUrl(playList.getImageUrl()!=null ? baseUrl+playList.getImageUrl():null);
        playListResponse.setAppUserName(playList.getAppUser().getName());
        playListResponse.setIsPublic(playList.getIsPublic());
        return  playListResponse;
    }
}
