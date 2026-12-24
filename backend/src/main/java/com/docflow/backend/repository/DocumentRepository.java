
package com.docflow.backend.repository;

import com.docflow.backend.entity.Document;
import com.docflow.backend.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    // Find all documents uploaded by a particular user
    List<Document> findByUploadedBy_Email(String email);

}
