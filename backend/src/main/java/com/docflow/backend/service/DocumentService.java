
package com.docflow.backend.service;

import com.docflow.backend.entity.Document;
import com.docflow.backend.entity.User;
import com.docflow.backend.repository.DocumentRepository;
import com.docflow.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDirectory;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "jpg", "jpeg", "png");

    public DocumentService(DocumentRepository documentRepository,
                           UserRepository userRepository) {

        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    // Extract a safe filename
    private String getSafeFileName(MultipartFile file) {

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid file name");
        }

        // Handle both Windows and Linux path separators
        String normalizedName = originalName.replace('\\', '/');

        return normalizedName.substring(
                normalizedName.lastIndexOf('/') + 1);
    }

    // Validate file size, extension and actual content
    private String validateFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a document");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }

        String fileName = getSafeFileName(file);

        int dotIndex = fileName.lastIndexOf(".");

        if (dotIndex <= 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException(
                    "Invalid file extension");
        }

        String extension = fileName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF, JPG and PNG files are allowed");
        }

        // Read the actual file signature
        byte[] signature;

        try (InputStream inputStream = file.getInputStream()) {
            signature = inputStream.readNBytes(8);
        }

        boolean validFile = false;

        if (extension.equals("pdf")) {

            validFile = signature.length >= 5
                    && signature[0] == '%'
                    && signature[1] == 'P'
                    && signature[2] == 'D'
                    && signature[3] == 'F'
                    && signature[4] == '-';

        } else if (extension.equals("jpg")
                || extension.equals("jpeg")) {

            validFile = signature.length >= 3
                    && (signature[0] & 0xFF) == 0xFF
                    && (signature[1] & 0xFF) == 0xD8
                    && (signature[2] & 0xFF) == 0xFF;

        } else if (extension.equals("png")) {

            byte[] pngSignature = {
                    (byte) 0x89, 0x50, 0x4E, 0x47,
                    0x0D, 0x0A, 0x1A, 0x0A
            };

            validFile = signature.length == 8;

            for (int i = 0; i < pngSignature.length
                    && validFile; i++) {

                if (signature[i] != pngSignature[i]) {
                    validFile = false;
                }
            }
        }

        if (!validFile) {
            throw new IllegalArgumentException(
                    "File content does not match its extension. "
                    + "Please upload a valid PDF, JPG or PNG file.");
        }

        return extension;
    }

    // Create upload directory
    private Path getUploadPath() throws IOException {

        Path uploadPath = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(uploadPath);

        return uploadPath;
    }

    // Generate a unique file path
    private Path createTargetPath(Path uploadPath, String extension) {

        String storedFileName = UUID.randomUUID()
                + "." + extension;

        Path targetPath = uploadPath.resolve(storedFileName)
                .normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new IllegalArgumentException(
                    "Invalid file path");
        }

        return targetPath;
    }

    // Upload Document
    public Document uploadDocument(String title, String category,
                                   String email, MultipartFile file)
                                   throws IOException {

        // Validate text fields
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document title is required");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document category is required");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Registered email is required");
        }

        // Find registered user
        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found. Please register first"));

        // Validate file
        String extension = validateFile(file);
        String safeOriginalName = getSafeFileName(file);

        // Create upload directory
        Path uploadPath = getUploadPath();

        // Generate unique filename
        Path targetPath = createTargetPath(uploadPath, extension);

        try {
            Files.copy(file.getInputStream(), targetPath);

            Document document = new Document(
                    title.trim(),
                    category.trim(),
                    safeOriginalName,
                    targetPath.toString(),
                    "PENDING",
                    user
            );

            return documentRepository.save(document);

        } catch (IOException | RuntimeException e) {

            Files.deleteIfExists(targetPath);
            throw e;
        }
    }

    // Get all documents uploaded by a user
    public List<Document> getUserDocuments(String email) {

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found"));

        return documentRepository.findByUploadedBy_Email(
                user.getEmail());
    }

    // Get uploaded document file
    public Path getDocumentFile(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Document not found"));

        Path filePath = Paths.get(document.getFilePath())
                .toAbsolutePath()
                .normalize();

        if (!Files.exists(filePath)
                || !Files.isRegularFile(filePath)) {

            throw new IllegalArgumentException(
                    "Document file not found");
        }

        return filePath;
    }

    // Resubmit a document after correction
    public Document resubmitDocument(Long id, String title,
                                     String category, String email,
                                     MultipartFile file) throws IOException {

        // Find existing document
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Document not found"));

        // Check document ownership
        if (email == null || email.trim().isEmpty()
                || !document.getUploadedBy().getEmail()
                        .equalsIgnoreCase(email.trim())) {

            throw new IllegalArgumentException(
                    "You are not authorized to resubmit this document");
        }

        // Allow resubmission only when correction is required
        if (!"CORRECTION_REQUIRED".equals(document.getStatus())) {
            throw new IllegalArgumentException(
                    "Only documents requiring correction can be resubmitted");
        }

        // Validate fields
        if (title == null || title.trim().isEmpty()
                || category == null || category.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Document title and category are required");
        }

        // Validate corrected file
        String extension = validateFile(file);
        String safeOriginalName = getSafeFileName(file);

        // Create upload directory
        Path uploadPath = getUploadPath();

        // Generate unique filename
        Path targetPath = createTargetPath(uploadPath, extension);

        // Store corrected file
        Files.copy(file.getInputStream(), targetPath);

        String oldFilePath = document.getFilePath();

        try {
            // Update existing document
            document.setTitle(title.trim());
            document.setCategory(category.trim());
            document.setFileName(safeOriginalName);
            document.setFilePath(targetPath.toString());
            document.setStatus("PENDING");
            document.setRemarks(null);

            Document updatedDocument =
                    documentRepository.save(document);

            // Delete old file after successful database update
            if (oldFilePath != null) {
                try {
                    Files.deleteIfExists(Paths.get(oldFilePath));
                } catch (IOException ignored) {
                    // Keep the updated document if old-file cleanup fails
                }
            }

            return updatedDocument;

        } catch (RuntimeException e) {

            Files.deleteIfExists(targetPath);
            throw e;
        }
    }
}
