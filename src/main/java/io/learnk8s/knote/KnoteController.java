package io.learnk8s.knote;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.BucketExistsArgs;

@Controller
public class KnoteController {
    
    @Autowired
    private NotesRepository notesRepository;
    
    @Autowired
    private KnoteProperties properties;
    
    @Autowired(required = false)
    private MinioClient minioClient;
    
    private Parser parser = Parser.builder().build();
    private HtmlRenderer renderer = HtmlRenderer.builder().build();
    
    @GetMapping("/")
    public String index(Model model) {
        getAllNotes(model);
        return "index";
    }
    
    @PostMapping("/note")
    public String saveNotes(
            @RequestParam("image") MultipartFile file,
            @RequestParam String description,
            @RequestParam(required = false) String publish,
            @RequestParam(required = false) String upload,
            Model model) throws IOException {
        
        if (publish != null && publish.equals("Publish")) {
            saveNote(description, model);
            getAllNotes(model);
            return "redirect:/";
        }
        
        if (upload != null && upload.equals("Upload")) {
            if (file != null && file.getOriginalFilename() != null
                    && !file.getOriginalFilename().isEmpty()) {
                uploadImage(file, description, model);
            }
            getAllNotes(model);
            return "index";
        }
        
        return "index";
    }
    
    private void getAllNotes(Model model) {
        List<Note> notes = notesRepository.findAll();
        Collections.reverse(notes);
        model.addAttribute("notes", notes);
    }
    
    private void saveNote(String description, Model model) {
        if (description != null && !description.trim().isEmpty()) {
            // Convert Markdown to HTML
            Node document = parser.parse(description.trim());
            String html = renderer.render(document);
            notesRepository.save(new Note(null, html));
            model.addAttribute("description", "");
        }
    }
    
    private void uploadImage(MultipartFile file, String description, Model model) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileId = UUID.randomUUID().toString() + extension;
            
            if (properties.isMinioEnabled() && minioClient != null) {
                // Upload to MinIO
                String bucketName = "knote-uploads";
                
                // Create bucket if not exists
                boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
                if (!found) {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                }
                
                // Upload file
                minioClient.putObject(
                    PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileId)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
                );
                
                // Return URL for MinIO (via service in Kubernetes)
                String imageUrl = "/minio/" + bucketName + "/" + fileId;
                model.addAttribute("description", description + " ![](" + imageUrl + ")");
            } else {
                // Fallback to local filesystem
                java.io.File uploadsDir = new java.io.File(properties.getUploadDir());
                if (!uploadsDir.exists()) {
                    uploadsDir.mkdirs();
                }
                file.transferTo(new java.io.File(properties.getUploadDir() + fileId));
                model.addAttribute("description", description + " ![](/uploads/" + fileId + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Failed to upload image: " + e.getMessage());
        }
    }
}