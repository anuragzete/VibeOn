package com.project.vibeon.service;

import com.project.vibeon.dto.request.SongRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.dto.response.SongAiInsightsResponse;
import com.project.vibeon.dto.response.SongResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public interface SongService {
    SongResponse addSong(SongRequest songRequest, @NotBlank(message = "songFile is required") MultipartFile songFile, MultipartFile imageFile, String email);

    Object getAllSongs(Long userId, int page, int size, String search);

    SongResponse getSongById(Long id);

    SongResponse updateSong(Long id, SongRequest songRequest, @NotNull(message = "songFile is required") MultipartFile songFile, MultipartFile imageFile, String email);

    MessageResponse deleteSong(Long id, String email);

    SongAiInsightsResponse getSongAiInsights(Long songId);


}
