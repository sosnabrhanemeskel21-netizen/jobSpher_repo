package com.jobSpher.jobSpher.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jobSpher.jobSpher.service.FileStorageService;

/**
 * File controller for file uploads and downloads
 */
@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {
        
        String[] allowedTypes;
        String subdirectory;
        
        switch (type.toLowerCase()) {
            case "resume":
                allowedTypes = new String[]{"application/pdf", "application/msword", 
                                           "application/vnd.openxmlformats-officedocument.wordprocessingml.document"};
                subdirectory = "resumes";
                break;
            case "payment":
                allowedTypes = new String[]{"image/", "application/pdf"};
                subdirectory = "payments";
                break;
            case "logo":
                allowedTypes = new String[]{"image/"};
                subdirectory = "logos";
                break;
            default:
                throw new RuntimeException("Invalid file type");
        }
        
        if (!fileStorageService.isValidFileType(file, allowedTypes)) {
            throw new RuntimeException("Invalid file type for " + type);
        }
        
        String filePath;
        try {
            filePath = fileStorageService.storeFile(file, subdirectory);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("filePath", filePath);
        response.put("message", "File uploaded successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/download/{*filePath}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String filePath) {
        try {
            byte[] fileContent = fileStorageService.loadFile(filePath);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filePath.substring(filePath.lastIndexOf("/") + 1));
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

