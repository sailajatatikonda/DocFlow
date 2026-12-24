
package com.docflow.backend.service;

import com.docflow.backend.entity.Document;
import com.docflow.backend.repository.DocumentRepository;

import org.springframework.stereotype.Service;

@Service
public class ReviewerService {

    private final DocumentRepository documentRepository;

    public ReviewerService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    // Approve a document
    public Document approveDocument(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Document not found"));

        // Check document status
        if (!"PENDING".equals(document.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending documents can be approved");
        }

        document.setStatus("APPROVED");
        document.setRemarks(null);

        return documentRepository.save(document);
    }

    // Reject a document with reason
    public Document rejectDocument(Long id, String remarks) {

        if (remarks == null || remarks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Rejection reason is required");
        }

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Document not found"));

        // Check document status
        if (!"PENDING".equals(document.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending documents can be rejected");
        }

        document.setStatus("REJECTED");
        document.setRemarks(remarks.trim());

        return documentRepository.save(document);
    }
    // Request document correction
public Document requestCorrection(Long id, String remarks) {

    if (remarks == null || remarks.trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Correction instructions are required");
    }

    Document document = documentRepository.findById(id)
            .orElseThrow(() ->
                    new IllegalArgumentException("Document not found"));

    if (!"PENDING".equals(document.getStatus())) {
        throw new IllegalArgumentException(
                "Only pending documents can be sent for correction");
    }

    document.setStatus("CORRECTION_REQUIRED");
    document.setRemarks(remarks.trim());

    return documentRepository.save(document);
}
}
