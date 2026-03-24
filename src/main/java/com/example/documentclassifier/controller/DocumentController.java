package com.example.documentclassifier.controller;

import com.example.documentclassifier.dto.ApiResponse;
import com.example.documentclassifier.dto.ClassifiedTextDTO;
import com.example.documentclassifier.entity.ClassifiedText;
import com.example.documentclassifier.entity.Document;
import com.example.documentclassifier.repository.ClassifiedTextRepository;
import com.example.documentclassifier.service.ClassificationService;
import com.example.documentclassifier.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ClassifiedTextRepository classifiedTextRepository;

    // Upload raw text
    @PostMapping("/text")
    public Document uploadText(@RequestBody String text) {
        return documentService.saveTextDocument(text);
    }

    // Upload PDF
    @Operation(summary = "Upload PDF document")
    @PostMapping("/pdf")
    public Document uploadPdf(@RequestParam("file") MultipartFile file) {
        return documentService.savePdfDocument(file);
    }

    // Trigger classification
    @PostMapping("/{id}/classify")
    public String classify(@PathVariable Long id) {
        classificationService.classifyDocument(id);
        return "Document classified successfully!";
    }
    @GetMapping("/{id}/results")
    public ApiResponse<List<ClassifiedTextDTO>> getResults(@PathVariable Long id) {

        List<ClassifiedTextDTO> data = classifiedTextRepository.findByDocumentId(id)
                .stream()
                .map(ct -> new ClassifiedTextDTO(
                        ct.getTextChunk(),
                        ct.getAssignedTopic(),
                        ct.getConfidence()
                ))
                .toList();

        return new ApiResponse<>(true, "Results fetched successfully", data);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {
        return classificationService.getDashboard();
    }
}