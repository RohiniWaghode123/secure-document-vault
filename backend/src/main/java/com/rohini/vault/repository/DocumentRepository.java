package com.rohini.vault.repository;

import com.rohini.vault.model.Document;
import com.rohini.vault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByOwner(User owner);
    Optional<Document> findByIdAndOwner(Long id, User owner);
    List<Document> findAllByOrderByUploadDateDesc();
}







