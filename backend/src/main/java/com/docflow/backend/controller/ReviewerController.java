
package com.docflow.backend.controller;

import com.docflow.backend.entity.Document;
import com.docflow.backend.dto.DocumentResponse;
import com.docflow.backend.repository.DocumentRepository;
import com.docflow.backend.service.ReviewerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviewer")
public class ReviewerController {

    private final DocumentRepository documentRepository;
    private final ReviewerService reviewerService;

    public ReviewerController(
            DocumentRepository documentRepository,
            ReviewerService reviewerService) {

        this.documentRepository = documentRepository;
        this.reviewerService = reviewerService;
    }

    // Get all submitted documents
    @GetMapping("/documents")
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {

        List<Document> documents = documentRepository.findAll();

        List<DocumentResponse> response = documents.stream()
                .map(doc -> new DocumentResponse(
                        doc.getId(),
                        doc.getTitle(),
                        doc.getCategory(),
                        doc.getFileName(),
                        doc.getStatus(),
                        doc.getRemarks(),
                        doc.getUploadedAt()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    // Approve document
    @PutMapping("/approve/{id}")
    public ResponseEntity<?> approveDocument(@PathVariable Long id) {

        try {
            Document document = reviewerService.approveDocument(id);

            return ResponseEntity.ok(
                    "Document approved successfully! ID: " + document.getId());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Reject document with reason
    @PutMapping("/reject/{id}")
    public ResponseEntity<?> rejectDocument(
            @PathVariable Long id,
            @RequestParam String remarks) {

        try {
            Document document =
                    reviewerService.rejectDocument(id, remarks);

            return ResponseEntity.ok(
                    "Document rejected successfully! Reason: "
                            + document.getRemarks());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Request document correction
    @PutMapping("/correction/{id}")
    public ResponseEntity<?> requestCorrection(
            @PathVariable Long id,
            @RequestParam String remarks) {

        try {
            Document document =
                    reviewerService.requestCorrection(id, remarks);

            return ResponseEntity.ok(
                    "Correction requested successfully! Instructions: "
                            + document.getRemarks());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
