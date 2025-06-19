package com.project.vibeon.repository;

import com.project.vibeon.entity.PlayList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayListRepo extends JpaRepository<PlayList,Long> {

    @Query("SELECT Distinct P from Playlist p JOIN PlayListSong ps ON p.id=ps.id where p.isPublic=true AND (LOWER(p.name) LIKE LOWER(CONCAT('%',:search,'%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%',:search,'%')))")
    Page<PlayList> findPublicPlaylistsWithSongsByNameOrDescription(String search, Pageable pageable);
    @Query("SELECT DISTINCT p FROM Playlist p JOIN PlayListSong ps ON p.id=ps.playlist.id where p.isPublic=true")
    Page<PlayList> findPublicPlaylistsWithSongs(Pageable pageable);


    Page<PlayList> findByAppUserIdAndNameContainingIgnoreCaseOrAppUserIdAndDescriptionContainingIgnoreCase(Long id, String name, Long id1, String description, Pageable pageable);

    Page<PlayList> findByAppUserId(Long id, Pageable pageable);
}
