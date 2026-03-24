package com.example.documentclassifier.service.impl;

import com.example.documentclassifier.entity.Document;
import com.example.documentclassifier.repository.DocumentRepository;
import com.example.documentclassifier.service.DocumentService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Override
    public Document saveTextDocument(String text) {
        Document doc = new Document();
        doc.setOriginalText(text);
        doc.setCreatedAt(LocalDateTime.now());
        return documentRepository.save(doc);
    }

    @Override
    public Document savePdfDocument(MultipartFile file) {
        try {
            PDDocument pdf = PDDocument.load(file.getInputStream());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(pdf);
            pdf.close();

            Document doc = new Document();
            doc.setOriginalText(text);
            doc.setCreatedAt(LocalDateTime.now());

            return documentRepository.save(doc);

        } catch (Exception e) {
            throw new RuntimeException("Error reading PDF: " + e.getMessage());
        }
    }


}