package com.project.vibeon.repository;

import com.project.vibeon.entity.PlayList;
import com.project.vibeon.entity.PlayListSong;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayListSongRepo extends JpaRepository<PlayListSong,Long> {
    @Modifying
    @Transactional
    void deleteBySongId(Long songId);

    boolean existsByPlaylistIdAndSongId(Long playlistId, Long songId);

    List<PlayListSong> findByPlaylistIdOrderByPositonAsc(Long playlistId);

    Optional<PlayListSong> findByPlaylistIdAndSongId(Long playlistId, Long songId);
    @Transactional
    @Modifying
    void deleteByPlaylistId(Long playlistId);
}



