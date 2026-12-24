
package com.docflow.backend.controller;

import com.docflow.backend.entity.Document;
import com.docflow.backend.dto.DocumentResponse;
import com.docflow.backend.service.DocumentService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    // Upload Document API
    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam(required = false) String email,
            @RequestParam MultipartFile file,
            Principal principal) {

        try {
            if (title == null || title.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Document title is required.");
            }

            if (category == null || category.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Please select a document category.");
            }

            Document document = documentService.uploadDocument(
                    title.trim(),
                    category.trim(),
                    principal.getName(),
                    file
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Document uploaded successfully! Status: "
                            + document.getStatus());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to save document. Please try again.");
        }
    }

    // Resubmit Corrected Document API
    @PutMapping("/{id}/resubmit")
    public ResponseEntity<?> resubmitDocument(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam(required = false) String email,
            @RequestParam MultipartFile file,
            Principal principal) {

        try {
            Document document = documentService.resubmitDocument(
                    id,
                    title,
                    category,
                    principal.getName(),
                    file
            );

            return ResponseEntity.ok(
                    "Document resubmitted successfully! Status: "
                            + document.getStatus());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to resubmit document. Please try again.");
        }
    }

    // Get Documents Of Logged-in User
    @GetMapping("/user/{email}")
    public ResponseEntity<?> getUserDocuments(
            @PathVariable String email,
            Principal principal) {

        try {
            List<Document> documents =
                    documentService.getUserDocuments(principal.getName());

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

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // View Uploaded Document API
    @GetMapping("/{id}/view")
    public ResponseEntity<?> viewDocument(
            @PathVariable Long id,
            Principal principal,
            Authentication authentication) {

        try {
            // Check whether the logged-in user owns this document
            boolean isOwner = documentService
                    .getUserDocuments(principal.getName())
                    .stream()
                    .anyMatch(doc -> doc.getId().equals(id));

            // Reviewers are allowed to view documents submitted by users
            boolean isReviewer = authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_REVIEWER"));

            if (!isOwner && !isReviewer) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("You are not allowed to view this document.");
            }

            Path filePath = documentService.getDocumentFile(id);

            Resource resource = new UrlResource(filePath.toUri());

            String contentType = Files.probeContentType(filePath);

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\""
                    )
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to view document.");
        }
    }
}
