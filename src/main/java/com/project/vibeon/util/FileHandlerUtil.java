package com.project.vibeon.util;


import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
public class FileHandlerUtil {
    @Value("${spring.storage.song.path}")
    private String path;
    @Value("${spring.storage.image.path}")
    private String imagePath;

    public String saveSongFileWithName(MultipartFile multipartFile,String customFileName){
        return saveFileWithCustomName(multipartFile,path,customFileName,"song");

    }

    private String saveFileWithCustomName(MultipartFile file, String path, String customFileName, String fileType) {
        if (file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file");
           }
            try {
                Path direction = Paths.get(path);
                if (!Files.exists(direction)) {
                    Files.createDirectories(direction);
                }
                Path destination = direction.resolve(customFileName);
                Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
                return customFileName;
            } catch (IOException e) {
                throw new RuntimeException("Failed to store " + fileType + " file: " + e.getMessage(), e);
            }
          }
          public String saveFileWithCustomName(MultipartFile file,String customFilePath){
                  return saveFileWithCustomName(file,imagePath,customFilePath,"image");
          }
        public Resource loadSongFile(String filename){
           return loadFile(filename,path);
        }
        public Resource loadImageFile(String filename){
            return loadFile(filename,imagePath);
        }

    private Resource loadFile(String filename, String path) {
        try{
                  Path filePath=Paths.get(path).resolve(filename).normalize();
                        Resource resource=new UrlResource(filePath.toUri());
                        if(resource.exists() && resource.isReadable()){
                               return  resource;
                        }else{
                            throw new RuntimeException("File not found "+filename);
                        }



        }catch (MalformedURLException ex){
            throw new RuntimeException("Error ladingFile: "+filename,ex);
        }
    }
    public void deleteSongFile(String fileName){
        deleteFile(fileName,path);
    }
    public void deleteImageFile(String filename){
           deleteFile(filename,imagePath);
    }
    private void deleteFile(String filename,String path){
          try{
              Path filePath=Paths.get(path).resolve(filename).normalize();
                Files.deleteIfExists(filePath);
          }catch (IOException ex){
              throw new RuntimeException("Failed to delete file:"+ex.getMessage(),ex);
          }
    }
    public String extractFileName(String url){
        if(url!=null && url.contains("/")){
            return url.substring(url.lastIndexOf("/")+1);
        }
        return null;
    }
    public String getFileExtension(String fileName){
        if(fileName!=null && fileName.contains(".")){
            return fileName.substring(fileName.lastIndexOf("."));
        }
        return  null;
    }




}
