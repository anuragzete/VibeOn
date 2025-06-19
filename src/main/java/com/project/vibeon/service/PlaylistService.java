package com.project.vibeon.service;

import com.project.vibeon.dto.request.PlaylistRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.dto.response.PlayListResponse;
import com.project.vibeon.dto.response.PlayListWithSongResponse;
import org.springframework.web.multipart.MultipartFile;

public interface PlaylistService {
    PlayListResponse createPlaylist(PlaylistRequest playlistRequest, MultipartFile imageFile, String email);

    PlayListResponse updatePlaylistPrivacy(Long id, boolean isPublic, String email);

    MessageResponse addSongToPlaylist(Long playlistId, Long songId, String email);

    MessageResponse removeSongFromPlaylist(Long playlistId, Long songId, String email);

    MessageResponse reorderSongInPlaylist(Long playlistId, Long songId, Integer newPosition, String email);

    PaginatedResponse<PlayListResponse>getAllPublicPlaylists(int page, int size, String search);

    PaginatedResponse<PlayListResponse> getMyPlaylists(String email, int page, int size, String search);

    PlayListWithSongResponse getPlaylistWithSongs(Long playlistId, String email);

    MessageResponse deletePlaylist(Long playlistId,String email);
}
