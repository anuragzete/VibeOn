package com.project.vibeon.serviceimpl;

import com.project.vibeon.dto.request.SongRequest;
import com.project.vibeon.dto.response.MessageResponse;
import com.project.vibeon.dto.response.PaginatedResponse;
import com.project.vibeon.dto.response.SongAiInsightsResponse;
import com.project.vibeon.dto.response.SongResponse;
import com.project.vibeon.entity.AppUser;
import com.project.vibeon.entity.Song;
import com.project.vibeon.repository.AppUserRepo;
import com.project.vibeon.repository.PlayListSongRepo;
import com.project.vibeon.repository.SongRepo;
import com.project.vibeon.service.GenericOllamaService;
import com.project.vibeon.service.SongService;
import com.project.vibeon.util.FileHandlerUtil;
import org.hibernate.annotations.Array;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SongServiceImpl implements SongService {
    @Autowired
    private SongRepo songRepo;
    @Autowired
    private AppUserRepo appUserRepo;
    @Autowired
    PlayListSongRepo playListSongRepo;
    @Autowired
    private FileHandlerUtil fileHandlerUtil;
    //generic Gemini Service
    @Autowired
    GenericOllamaService genericOllamaService;
    @Value("${app.base.url}")
    private String baseUrl;
    @Override
    public SongResponse addSong(SongRequest songRequest, MultipartFile songFile, MultipartFile imageFile, String email) {
        AppUser appUser=getUserByEmail(email);
        String uniqueId= UUID.randomUUID().toString();
        Song song=new Song();
        song.setAppUser(appUser);
        updateSongMetadate(song,songRequest);
        String songUrl=processSongFile(songFile,uniqueId);
        song.setSongUrl(songUrl);
        String imageUrl=processImageFile(imageFile,uniqueId);
        song.setImageUrl(imageUrl);
        Song savedSong=songRepo.save(song);
        return SongResponse.fromEntity(savedSong,baseUrl);
    }

    @Override
    public Object getAllSongs(Long userId, int page, int size, String search) {
      Pageable pageable=PageRequest.of(page,size);
       Page<Song> songPage;
       boolean hasSearch=search!=null &&!search.trim().isEmpty();
       boolean hasUserId=userId!=null;
       if(hasSearch && hasUserId){
           songPage=songRepo.findByAppUserIdAndTitleContainingIgnoreCaseOrAppUserIdAndArtistContainingIgnoreCase(userId,search.trim(),userId,search.trim(),pageable);
       }else if(hasSearch){
         songPage=songRepo.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(search.trim(),search.trim(),pageable);
       }
       else if(hasUserId){
          songPage=songRepo.findByAppUserId(userId,pageable);
       }else {
           songPage=songRepo.findAll(pageable);
       }
        List<SongResponse>songResponses=songPage.stream().map(s->SongResponse.fromEntity(s,baseUrl)).collect(Collectors.toList());
       return new PaginatedResponse<>(
               songResponses,songPage.getNumber(),songPage.getSize(),songPage.getTotalPages(),songPage.isLast(),songPage.isFirst());
    }

    @Override
    public SongResponse getSongById(Long id) {
              Song song= songRepo.findById(id).orElseThrow(()->new RuntimeException("Song not found "));
               return SongResponse.fromEntity(song,baseUrl);
    }

    @Override
    public SongResponse updateSong(Long id, SongRequest songRequest, MultipartFile songFile, MultipartFile imageFile, String email) {
        Song song=validateSongAccess(id,email);
        updateSongMetadate(song,songRequest);

        if(songFile!=null && !songFile.isEmpty()){
            deleteOldSongFile(song.getSongUrl());
            String uniqueId=UUID.randomUUID().toString();
            String songUrl=processSongFile(songFile,uniqueId);
            song.setSongUrl(songUrl);

        }
        if(imageFile!=null &&!imageFile.isEmpty()){
              deleteOldImageFile(song.getImageUrl());
              String uniqueId=UUID.randomUUID().toString();
               String imageUrl=processImageFile(imageFile,uniqueId);
               song.setImageUrl(imageUrl);
        }
        Song updatedSong=songRepo.save(song);
        return SongResponse.fromEntity(updatedSong,baseUrl);
    }

    @Override
    public MessageResponse deleteSong(Long id, String email) {
        Song song=validateSongAccess(id,email);
          playListSongRepo.deleteBySongId(id);
          deleteSongFiles(song);
          songRepo.delete(song);
          return new MessageResponse("song deleted successfully");
    }

    @Override
    public SongAiInsightsResponse getSongAiInsights(Long songId) {
        Song song=songRepo.findById(songId).orElseThrow(()->new RuntimeException("song is not found"));
        String prompt=buildSongAnalysisPrompt(song);
       return genericOllamaService.generateContent(prompt, SongAiInsightsResponse.class);
    }




    private Song validateSongAccess(Long id, String email) {
             Song song=songRepo.findById(id).orElseThrow(()->new RuntimeException("song  not found"));
             AppUser appUser=getUserByEmail(email);
             boolean isOwner=song.getAppUser().getId().equals(appUser.getId());
             boolean isAdmin="ADMIN".equals(appUser.getRole());
             if(!isAdmin && !isOwner){
                 throw new RuntimeException("You don't have to permission to modify this song");
             }
             return song;

    }


    private void updateSongMetadate(Song song, SongRequest songRequest) {
        song.setTitle(songRequest.getTitle());
        song.setArtist(songRequest.getArtist());

    }

    private AppUser getUserByEmail(String email) {
        return appUserRepo.findByEmail(email).orElseThrow(()->new RuntimeException("user not found"));
    }
    private String processSongFile(MultipartFile songFile, String uniqueId) {
       String songExtension=fileHandlerUtil.getFileExtension(songFile.getOriginalFilename());
       String songFilename=uniqueId+songExtension;
       fileHandlerUtil.saveSongFileWithName(songFile,songFilename);
        return "/api/file/song/"+songFilename;
    }
    private String processImageFile(MultipartFile imageFile, String uniqueId) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        String imageExtension = fileHandlerUtil.getFileExtension(imageFile.getOriginalFilename());
        String imageFilename = uniqueId + imageExtension;
        fileHandlerUtil.saveFileWithCustomName(imageFile, imageFilename);
        return "/api/file/image/" + imageFilename;
    }

    private void deleteOldImageFile(String imageUrl) {
                  if(imageUrl!=null){
                      String oldImageFile=fileHandlerUtil.extractFileName(imageUrl);
                       if(oldImageFile!=null){
                           fileHandlerUtil.deleteImageFile(oldImageFile);
                       }
                  }
    }
    private void deleteOldSongFile(String songUrl) {
        if(songUrl!=null){
            String oldSongFilename=fileHandlerUtil.extractFileName(songUrl);
            if(oldSongFilename!=null){
                fileHandlerUtil.deleteSongFile(oldSongFilename);
            }

        }
    }
    private void deleteSongFiles(Song song){
        deleteOldSongFile(song.getSongUrl());
         deleteOldImageFile(song.getImageUrl());
    }

    private String buildSongAnalysisPrompt(Song song) {
         return  String.format("""
       Analyze the song "%s" by '%s' and provide detailed insights in json format.
       
       Return a JSON object with the following structure:{
       "analysis: "a detailed 2-3 sentence analysis of the track's musical characteristics,production quality, and emotional impact",
       "moods":["List","of","4-6","keywords"],
       "genre":"Primary genre classification",
       "tempo":120,
       "key":"Musical key(e.g.,C Major,D Minor)",
       "energy":7,
       "similarArtists":["List","of","4-6","similar","artists"],
       "recommendedFor": "A 1-2 sentence recommendation about when and where to listen to this song
       }
       Important:
       -The 'tempo' should be an estimated BPM(beats per minute) between 60-200
       -The 'energy' should be a rating from 1-10,
       -Bse your analysis on the artist's typical style and the song title
       -Be creative but realistic
       -Return Only the JSON object,no additional text
       """,song.getTitle(),
            song.getArtist()
       );
    }

}
