package com.rohini.vault.service;

import com.rohini.vault.model.Document;
import com.rohini.vault.model.User;
import com.rohini.vault.repository.DocumentRepository;
import com.rohini.vault.repository.UserRepository;
import com.rohini.vault.util.FileEncryptionUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * Document Service
 * Handles file upload, download, and deletion with encryption
 */
@Service
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final FileEncryptionUtil fileEncryptionUtil;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    public DocumentService(DocumentRepository documentRepository, UserRepository userRepository, 
                          FileEncryptionUtil fileEncryptionUtil) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.fileEncryptionUtil = fileEncryptionUtil;
    }
    
    /**
     * Upload and encrypt a document
     * 
     * @param file MultipartFile from request
     * @param username Authenticated user's username
     * @param description Optional description
     * @return Saved Document entity
     */
    public Document uploadDocument(MultipartFile file, String username, String description) throws Exception {
        // Get user from database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        // Create user-specific upload directory: uploads/<username>/
        Path userUploadPath = Paths.get(uploadDir, username);
        if (!Files.exists(userUploadPath)) {
            Files.createDirectories(userUploadPath);
        }
        
        // Generate unique filename using UUID
        String originalFileName = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String storedFileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = userUploadPath.resolve(storedFileName);
        
        // Read file bytes
        byte[] fileBytes = file.getBytes();
        
        // Encrypt file data
        byte[] encryptedData = fileEncryptionUtil.encrypt(fileBytes);
        
        // Write encrypted data to disk
        Files.write(filePath, encryptedData);
        
        // Create and save document metadata
        Document document = new Document();
        document.setFilename(storedFileName);
        document.setOriginalFilename(originalFileName);
        document.setPath(filePath.toString());
        document.setFileSize(file.getSize());
        document.setContentType(file.getContentType());
        document.setOwner(user);
        document.setDescription(description);
        document.setEncrypted(true);
        
        return documentRepository.save(document);
    }
    
    /**
     * Get all documents for a specific user
     * 
     * @param username Authenticated user's username
     * @return List of user's documents
     */
    public List<Document> getUserDocuments(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return documentRepository.findByOwner(user);
    }
    
    /**
     * Download and decrypt a document
     * 
     * @param documentId Document ID
     * @param username Authenticated user's username
     * @return Decrypted file as Resource
     */
    public Resource downloadDocument(Long documentId, String username) throws Exception {
        // Get user from database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        // Find document and verify ownership
        Document document = documentRepository.findByIdAndOwner(documentId, user)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        // Read encrypted file from disk
        Path filePath = Paths.get(document.getPath());
        if (!Files.exists(filePath)) {
            throw new RuntimeException("File not found on server: " + document.getOriginalFilename());
        }
        
        byte[] encryptedData = Files.readAllBytes(filePath);
        
        // Decrypt file data
        byte[] decryptedData = fileEncryptionUtil.decrypt(encryptedData);
        
        // Create temporary directory if it doesn't exist
        Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), "vault-downloads");
        if (!Files.exists(tempDir)) {
            Files.createDirectories(tempDir);
        }
        
        // Create temporary file with original filename for better compatibility
        String safeName = document.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        Path tempFile = tempDir.resolve(UUID.randomUUID().toString() + "-" + safeName);
        Files.write(tempFile, decryptedData);
        
        // Mark temp file for deletion on exit
        tempFile.toFile().deleteOnExit();
        
        // Create resource for download
        Resource resource = new UrlResource(tempFile.toUri());
        
        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new RuntimeException("Could not read file: " + document.getOriginalFilename());
        }
    }
    
    /**
     * Delete a document (file and database record)
     * 
     * @param documentId Document ID
     * @param username Authenticated user's username
     */
    public void deleteDocument(Long documentId, String username) throws IOException {
        // Get user from database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        // Find document and verify ownership
        Document document = documentRepository.findByIdAndOwner(documentId, user)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
        
        // Delete physical file from disk
        Path filePath = Paths.get(document.getPath());
        Files.deleteIfExists(filePath);
        
        // Delete document record from database
        documentRepository.delete(document);
    }
    
    /**
     * Get document by ID (for admin or ownership verification)
     * 
     * @param documentId Document ID
     * @param username Authenticated user's username
     * @return Document entity
     */
    public Document getDocument(Long documentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        return documentRepository.findByIdAndOwner(documentId, user)
                .orElseThrow(() -> new RuntimeException("Document not found or access denied"));
    }
}



