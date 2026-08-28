package com.rikkei.assistant.controller;

import com.rikkei.assistant.entity.DocumentMeta;
import com.rikkei.assistant.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingest() {
        return ResponseEntity.ok(documentService.ingestDefault());
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(documentService.uploadAndIngest(file));
    }

    @GetMapping
    public List<DocumentMeta> list() {
        return documentService.listDocuments();
    }

    @GetMapping("/search")
    public List<DocumentMeta> search(@RequestParam String keyword) {
        return documentService.searchDocuments(keyword);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(Map.of("success", true, "id", id));
    }
}
