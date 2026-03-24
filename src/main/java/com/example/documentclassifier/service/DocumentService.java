package com.example.documentclassifier.service;

import com.example.documentclassifier.entity.Document;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    Document saveTextDocument(String text);

    Document savePdfDocument(MultipartFile file);

}