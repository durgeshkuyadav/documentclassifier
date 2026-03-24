package com.example.documentclassifier.service;

import java.util.Map;

public interface ClassificationService {

    void classifyDocument(Long documentId);

    Map<String, Object> getDashboard();   // ✅ ADD HERE
}