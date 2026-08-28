package com.rikkei.assistant.repository;

import com.rikkei.assistant.entity.DocumentMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentMetaRepository extends JpaRepository<DocumentMeta, Long> {
    List<DocumentMeta> findByFileNameContainingIgnoreCase(String keyword);
}
