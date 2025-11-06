package com.rohini.vault.controller;

import com.rohini.vault.model.Document;
import com.rohini.vault.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Document Controller
 * REST API endpoints for document operations
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    
    private final DocumentService documentService;
    
    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }
    
    /**
     * Upload a new document
     * POST /api/documents/upload
     * 
     * @param file MultipartFile from form data
     * @param description Optional description
     * @param authentication Spring Security authentication (JWT)
     * @return Uploaded document metadata
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication
    ) {
        try {
            // Get authenticated username from JWT token
            String username = authentication.getName();
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please select a file to upload"));
            }
            
            // Upload and encrypt document
            Document document = documentService.uploadDocument(file, username, description);
            
            // Return success response
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Document uploaded and encrypted successfully");
            response.put("document", document);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Error uploading file: " + e.getMessage()));
        }
    }
    
    /**
     * Get all documents for authenticated user
     * GET /api/documents
     * 
     * @param authentication Spring Security authentication (JWT)
     * @return List of user's documents
     */
    @GetMapping
    public ResponseEntity<List<Document>> getUserDocuments(Authentication authentication) {
        try {
            String username = authentication.getName();
            List<Document> documents = documentService.getUserDocuments(username);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Download and decrypt a document
     * GET /api/documents/download/{id}
     * 
     * @param id Document ID
     * @param authentication Spring Security authentication (JWT)
     * @return Decrypted file as downloadable resource
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            
            // Get document metadata
            Document document = documentService.getDocument(id, username);
            
            // Download and decrypt file
            Resource resource = documentService.downloadDocument(id, username);
            
            // Determine content type
            String contentType = document.getContentType();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "application/octet-stream";
            }
            
            // Set headers for file download
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + document.getOriginalFilename() + "\"")
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(resource.contentLength()))
                    .body(resource);
                    
        } catch (Exception e) {
            e.printStackTrace(); // Log the error for debugging
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Delete a document
     * DELETE /api/documents/{id}
     * 
     * @param id Document ID
     * @param authentication Spring Security authentication (JWT)
     * @return Success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocument(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            documentService.deleteDocument(id, username);
            
            return ResponseEntity.ok()
                    .body(Map.of("message", "Document deleted successfully"));
                    
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Error deleting document: " + e.getMessage()));
        }
    }
    
    /**
     * Get single document metadata
     * GET /api/documents/{id}
     * 
     * @param id Document ID
     * @param authentication Spring Security authentication (JWT)
     * @return Document metadata
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getDocument(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            String username = authentication.getName();
            Document document = documentService.getDocument(id, username);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}



