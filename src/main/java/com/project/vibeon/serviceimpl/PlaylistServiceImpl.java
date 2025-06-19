package com.project.vibeon.serviceimpl;

import com.project.vibeon.dto.request.PlaylistRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.dto.response.PlayListResponse;
import com.project.vibeon.dto.response.PlayListWithSongResponse;
import com.project.vibeon.entity.AppUser;
import com.project.vibeon.entity.PlayList;
import com.project.vibeon.entity.PlayListSong;
import com.project.vibeon.entity.Song;
import com.project.vibeon.repository.AppUserRepo;
import com.project.vibeon.repository.PlayListRepo;
import com.project.vibeon.repository.PlayListSongRepo;
import com.project.vibeon.repository.SongRepo;
import com.project.vibeon.service.PlaylistService;
import com.project.vibeon.util.FileHandlerUtil;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PlaylistServiceImpl implements PlaylistService {
    @Autowired
    AppUserRepo appUserRepo;
    @Autowired
    PlayListRepo playListRepo;
    @Autowired
    SongRepo songRepo;
    @Autowired
    PlayListSongRepo playListSongRepo;
    @Autowired
    FileHandlerUtil fileHandlerUtil;
    @Value("${app.base.url}")
    private String baseUrl;

    @Override
    public PlayListResponse createPlaylist(PlaylistRequest playlistRequest, MultipartFile imageFile, String email) {
        AppUser appUser = getUserByEmail(email);
        PlayList playList = new PlayList();
        playList.setName(playlistRequest.getName());
        playList.setDescription(playlistRequest.getDescription());
        playList.setIsPublic(playlistRequest.getIsPublic());
        playList.setAppUser(appUser);
        if (imageFile != null && !imageFile.isEmpty()) {
            String uniqueId = UUID.randomUUID().toString();
            String imageExtension = fileHandlerUtil.getFileExtension(imageFile.getOriginalFilename());
            String imageFilename = uniqueId + imageExtension;
            fileHandlerUtil.saveFileWithCustomName(imageFile, imageFilename);
            playList.setImageUrl("/api/file/image/" + imageFilename);

        }
        PlayList savedPlaylist = playListRepo.save(playList);
        return PlayListResponse.fromEntity(savedPlaylist, baseUrl);
    }

    @Override
    public PlayListResponse updatePlaylistPrivacy(Long id, boolean isPublic, String email) {
        PlayList playList = validatePlaylistAccess(id, email);
        playList.setIsPublic(isPublic);
        PlayList udatedPlaylist = playListRepo.save(playList);
        return PlayListResponse.fromEntity(playList, baseUrl);
    }

    private AppUser getUserByEmail(String email) {
        return appUserRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("user not found"));
    }

    private PlayList validatePlaylistAccess(Long id, String email) {
        PlayList playList = playListRepo.findById(id).orElseThrow(() -> new RuntimeException("playlist not found"));
        AppUser appUser = getUserByEmail(email);
        boolean isOwner = playList.getAppUser().getId().equals(appUser.getId());
        boolean isAdmin = "ADMIN".equals(appUser.getRole());
        if (!isAdmin && isOwner) {
            throw new RuntimeException("you don't have an permission to modify this playlist");
        }
        return playList;
    }

    @Override
    public MessageResponse addSongToPlaylist(Long playlistId, Long songId, String email) {
        PlayList playList = validatePlaylistAccess(playlistId, email);
        Song song = songRepo.findById(songId).orElseThrow(() -> new RuntimeException("song does not exists"));
        if (playListSongRepo.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new RuntimeException("song already is in playlist");
        }
        List<PlayListSong> existingSong = playListSongRepo.findByPlaylistIdOrderByPositonAsc(playlistId);
        int nextPosition = existingSong.isEmpty() ? 1 : existingSong.get(existingSong.size() - 1).getPosition() + 1;
        PlayListSong playListSong = new PlayListSong();
        playListSong.setSong(song);
        playListSong.setPlayList(playList);
        playListSong.setPosition(nextPosition);
        playListSongRepo.save(playListSong);
        return new MessageResponse("song added to playlist successfully");
    }

    @Override
    public MessageResponse removeSongFromPlaylist(Long playlistId, Long songId, String email) {
        validatePlaylistAccess(playlistId, email);
        PlayListSong playListSong = playListSongRepo.findByPlaylistIdAndSongId(playlistId, songId).orElseThrow(() -> new RuntimeException("song not found in playlist"));
        int positon = playListSong.getPosition();
        playListSongRepo.delete(playListSong);
        List<PlayListSong> songAfterRemoved = playListSongRepo.findByPlaylistIdOrderByPositonAsc(playlistId);
        for (PlayListSong song : songAfterRemoved) {
            if (song.getPosition() > positon) {
                song.setPosition(song.getPosition() - 1);
                playListSongRepo.save(song);
            }
        }

        return new MessageResponse("song removed from playlist successfully");

    }

    @Override
    public MessageResponse reorderSongInPlaylist(Long playlistId, Long songId, Integer newPosition, String email) {
      PlayList playList= validatePlaylistAccess(playlistId,email);
      PlayListSong playListSong=playListSongRepo.findByPlaylistIdAndSongId(playlistId,songId).orElseThrow(()->new RuntimeException("song not found in playlist"));
      List<PlayListSong>allSong=playListSongRepo.findByPlaylistIdOrderByPositonAsc(playlistId);
      if(newPosition<1 || newPosition> allSong.size()){
          throw new RuntimeException("invalid positon.must be between 1 and "+allSong.size());
      }
     int currentPositon=playListSong.getPosition();
      if(currentPositon==newPosition){
          return new MessageResponse("song is already at positon");
      }
      if(newPosition>currentPositon){
          for(PlayListSong song:allSong){
                  if(song.getPosition()>currentPositon && song.getPosition()<=newPosition){
                      song.setPosition(song.getPosition()-1);
                      playListSongRepo.save(song);
                  }
          }
      }else{
          for(PlayListSong s:allSong){
             if(s.getPosition()>=newPosition && s.getPosition()<currentPositon){
                   s.setPosition(s.getPosition()+1);
                   playListSongRepo.save(s);
             }
          }
      }
      playListSong.setPosition(newPosition);
      playListSongRepo.save(playListSong);
      List<PlayListSong>finalSong=playListSongRepo.findByPlaylistIdOrderByPositonAsc(playlistId);
      int normalizedPosition=1;
      for(PlayListSong song:finalSong){
          if(song.getPosition()!=normalizedPosition){
                song.setPosition(normalizedPosition);
                playListSongRepo.save(song);
          }
          normalizedPosition++;
      }
      return new MessageResponse("Song positon updated successfully "+newPosition);
    }

    @Override
    public PaginatedResponse<PlayListResponse> getAllPublicPlaylists(int page, int size, String search) {
       Pageable pageable= PageRequest.of(page,size);
       Page<PlayList> playlistPage;
       if(search!=null && search.trim().isEmpty()){
            playlistPage=playListRepo.findPublicPlaylistsWithSongsByNameOrDescription(search.trim(),pageable);
       }else{
           playlistPage=playListRepo.findPublicPlaylistsWithSongs(pageable);
       }
       List<PlayListResponse>playListResponses=playlistPage.getContent().stream().map(pp->PlayListResponse.fromEntity(pp,baseUrl)).collect(Collectors.toList());
       return new PaginatedResponse<>(
               playListResponses,
               playlistPage.getNumber(),
               playlistPage.getSize(),
               playlistPage.getTotalPages(),
               playlistPage.isLast(),
               playlistPage.isFirst()
       );
    }

    @Override
    public PaginatedResponse<PlayListResponse> getMyPlaylists(String email, int page, int size, String search) {
         AppUser appUser=getUserByEmail(email);
         Pageable pageable=PageRequest.of(page,size);
         Page<PlayList>playListPage;
         if(search!=null && !search.trim().isEmpty()){
             playListPage=playListRepo.findByAppUserIdAndNameContainingIgnoreCaseOrAppUserIdAndDescriptionContainingIgnoreCase(appUser.getId(),search.trim(),appUser.getId(),search.trim(),pageable);
         }else{
           playListPage=playListRepo.findByAppUserId(appUser.getId(),pageable);
         }
         List<PlayListResponse>response=playListPage.getContent().stream().map(pp->PlayListResponse.fromEntity(pp,baseUrl)).collect(Collectors.toList());
        return new PaginatedResponse<>(
                response,
                playListPage.getNumber(),
                playListPage.getSize(),
                playListPage.getTotalPages(),
                playListPage.isLast(),
                playListPage.isFirst()
        );
    }

    @Override
    public PlayListWithSongResponse getPlaylistWithSongs(Long playlistId, String email) {
         PlayList playList=playListRepo.findById(playlistId).orElseThrow(()->new RuntimeException("play list is not found "));
         if(!playList.getIsPublic()){
            if(email==null){
                throw new RuntimeException("this playlist is private");
            }
            AppUser appUser=getUserByEmail(email);
            boolean isOwner=playList.getAppUser().getId().equals(appUser.getId());
            boolean isAdmin="ADMIN".equals(appUser.getRole());
            if(!isAdmin && isOwner){
                throw new RuntimeException("this playlist is private");
            }
         }
        List<PlayListSong>playListSongs=playListSongRepo.findByPlaylistIdOrderByPositonAsc(playlistId);
         return PlayListWithSongResponse.fronEntity(playList,playListSongs,baseUrl);
    }

    @Override
    public MessageResponse deletePlaylist(Long playlistId,String email) {
          PlayList playList=validatePlaylistAccess(playlistId,email);
          playListSongRepo.deleteByPlaylistId(playlistId);
          playListRepo.delete(playList);
          return new MessageResponse("Play is deleted successfully");
    }


}
