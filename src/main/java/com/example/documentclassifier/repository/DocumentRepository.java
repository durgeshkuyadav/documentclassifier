package com.example.documentclassifier.repository;

import com.example.documentclassifier.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}