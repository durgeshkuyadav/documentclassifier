package com.example.documentclassifier.controller;

import com.example.documentclassifier.dto.ApiResponse;
import com.example.documentclassifier.dto.ClassifiedTextDTO;
import com.example.documentclassifier.entity.Document;
import com.example.documentclassifier.repository.ClassifiedTextRepository;
import com.example.documentclassifier.service.ClassificationService;
import com.example.documentclassifier.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    //  Upload raw text
    @PostMapping("/text")
    public Document uploadText(@RequestBody String text) {
        return documentService.saveTextDocument(text);
    }

    //  Upload PDF
//    @Operation(summary = "Upload PDF document")
//    @PostMapping(value = "/pdf", consumes = "multipart/form-data")
//    public Document uploadPdf(@RequestParam("file") MultipartFile file) {
//        return documentService.savePdfDocument(file);
//    }
    @Operation(summary = "Upload PDF document")
    @PostMapping(value = "/pdf", consumes = "multipart/form-data")
    public Document uploadPdf(
            @RequestPart("file") MultipartFile file
    ) {
        return documentService.savePdfDocument(file);
    }

    //  Trigger classification
    @PostMapping("/{id}/classify")
    public String classify(@PathVariable Long id) {
        classificationService.classifyDocument(id);
        return "Document classified successfully!";
    }

    //  Pagination + DTO + Clean Response
    @GetMapping("/{id}/results")
    public ApiResponse<Page<ClassifiedTextDTO>> getResults(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {

        Page<ClassifiedTextDTO> data = classifiedTextRepository
                .findByDocumentId(id, PageRequest.of(page, size))
                .map(ct -> new ClassifiedTextDTO(
                        ct.getTextChunk(),
                        ct.getAssignedTopic(),
                        ct.getConfidence()
                ));

        return new ApiResponse<>(true, "Results fetched successfully", data);
    }

    //  Dashboard API
    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {
        return classificationService.getDashboard();
    }
}