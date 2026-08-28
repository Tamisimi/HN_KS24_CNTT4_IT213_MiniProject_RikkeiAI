package com.rikkei.assistant.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_meta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentMeta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private String contentType;
    private Long fileSize;
    private Integer chunkCount;
    private String status;
    private LocalDateTime uploadedAt;
    private LocalDateTime ingestedAt;
}
