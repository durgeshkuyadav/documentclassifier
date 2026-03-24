package com.example.documentclassifier.repository;

import com.example.documentclassifier.entity.ClassifiedText;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassifiedTextRepository extends JpaRepository<ClassifiedText, Long> {

    List<ClassifiedText> findByDocumentId(Long documentId);

    Page<ClassifiedText> findByDocumentId(Long documentId, Pageable pageable);

    void deleteByDocumentId(Long documentId);
}