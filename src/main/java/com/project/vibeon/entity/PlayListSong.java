package com.project.vibeon.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "playlist_song")
public class PlayListSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="playlist_id",nullable = false)
    private PlayList playList;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="song_id",nullable = false)
    private Song song;
    @CreationTimestamp
    @Column(name="added_at",nullable = false,updatable = false)
    private LocalDateTime addedAt;
    @Column(nullable = false)
    private Integer position;

}
