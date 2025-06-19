package com.project.vibeon.controller;

import com.project.vibeon.dto.response.SongAiInsightsResponse;
import com.project.vibeon.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/song")
public class SongController {
    @Autowired
    private SongService songService;
    @GetMapping("/getSongAiInsight/{songId}")
    public ResponseEntity<SongAiInsightsResponse>getSongAiInsights(@PathVariable Long songId){
        SongAiInsightsResponse songAiInsightsResponse=songService.getSongAiInsights(songId);
          return ResponseEntity.ok(songAiInsightsResponse);
    }
}
