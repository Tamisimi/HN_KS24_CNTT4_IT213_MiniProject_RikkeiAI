package com.rikkei.assistant.service;

import com.rikkei.assistant.entity.DocumentMeta;
import com.rikkei.assistant.repository.DocumentMetaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final VectorStore vectorStore;
    private final DocumentMetaRepository documentMetaRepository;
    private final JdbcTemplate jdbcTemplate;

    @Value("${rikkei.documents.pdf-classpath:Rikkeisoft_SoTayNhanVien_2026.pdf}")
    private String defaultPdf;

    @Value("${rikkei.documents.upload-dir:./uploads}")
    private String uploadDir;

    public DocumentService(VectorStore vectorStore,
                           DocumentMetaRepository documentMetaRepository,
                           JdbcTemplate jdbcTemplate) {
        this.vectorStore = vectorStore;
        this.documentMetaRepository = documentMetaRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> ingestDefault() {
        return ingestResource(new ClassPathResource(defaultPdf), defaultPdf);
    }

    public Map<String, Object> uploadAndIngest(MultipartFile file) throws IOException {
        Path dir = Path.of(uploadDir);
        Files.createDirectories(dir);
        Path target = dir.resolve(file.getOriginalFilename());
        file.transferTo(target);
        return ingestResource(new FileSystemResource(target), file.getOriginalFilename());
    }

    public Map<String, Object> ingestResource(Resource resource, String fileName) {
        try {
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            List<Document> docs = reader.get();
            TokenTextSplitter splitter = new TokenTextSplitter(800, 100, 5, 10000, true);
            List<Document> chunks = splitter.apply(docs);
            chunks.forEach(d -> {
                d.getMetadata().put("source", fileName);
                d.getMetadata().put("type", "internal-policy");
            });
            vectorStore.add(chunks);

            DocumentMeta meta = DocumentMeta.builder()
                    .fileName(fileName)
                    .contentType("application/pdf")
                    .chunkCount(chunks.size())
                    .status("INGESTED")
                    .uploadedAt(LocalDateTime.now())
                    .ingestedAt(LocalDateTime.now())
                    .build();
            documentMetaRepository.save(meta);

            log.info("Ingested {} chunks from {}", chunks.size(), fileName);
            return Map.of("success", true, "fileName", fileName, "chunks", chunks.size(), "documentId", meta.getId());
        } catch (Exception e) {
            log.error("Ingest failed: {}", e.getMessage(), e);
            throw new RuntimeException("Ingest failed: " + e.getMessage(), e);
        }
    }

    public List<DocumentMeta> listDocuments() {
        return documentMetaRepository.findAll();
    }

    public List<DocumentMeta> searchDocuments(String keyword) {
        return documentMetaRepository.findByFileNameContainingIgnoreCase(keyword);
    }

    public void deleteDocument(Long id) {
        documentMetaRepository.deleteById(id);
    }

    public boolean isVectorStoreEmpty() {
        try {
            Integer c = jdbcTemplate.queryForObject("SELECT count(*) FROM vector_store", Integer.class);
            return c == null || c == 0;
        } catch (Exception e) {
            return true;
        }
    }
}
