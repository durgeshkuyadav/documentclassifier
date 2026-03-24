package com.example.documentclassifier.service.impl;

import com.example.documentclassifier.entity.*;
import com.example.documentclassifier.repository.*;
import com.example.documentclassifier.service.ClassificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ClassificationServiceImpl implements ClassificationService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private ClassifiedTextRepository classifiedTextRepository;

    @Override
    public void classifyDocument(Long documentId) {

        Document document = documentRepository.findById(documentId).orElseThrow();

        String text = document.getOriginalText();

        // 🔹 Step 1: Split into sentences
        String[] sentences = text.split("[.!?]");

        List<Topic> topics = topicRepository.findAll();

        for (String sentence : sentences) {

            if (sentence.trim().isEmpty()) continue;

            String cleanSentence = sentence.trim().toLowerCase();

            String bestTopic = "UNCLASSIFIED";
            int maxScore = 0;

            // 🔹 Step 2: Compare with each topic
            for (Topic topic : topics) {

                String[] keywords = topic.getKeywords().split(",");

                int score = 0;

                for (String keyword : keywords) {
                    if (cleanSentence.contains(keyword.trim().toLowerCase())) {
                        score++;
                    }
                }

                if (score > maxScore) {
                    maxScore = score;
                    bestTopic = topic.getTitle();
                }
            }

            // 🔹 Step 3: Calculate confidence
            double confidence = maxScore == 0 ? 0.0 : (double) maxScore / 5;

            // 🔹 Step 4: Save result
            ClassifiedText result = new ClassifiedText();
            result.setDocumentId(documentId);
            result.setTextChunk(sentence.trim());
            result.setAssignedTopic(bestTopic);
            result.setConfidence(confidence);

            classifiedTextRepository.save(result);
        }
    }

    @Override
    public Map<String, Object> getDashboard() {

        Map<String, Object> data = new HashMap<>();

        long totalDocs = documentRepository.count();
        long totalChunks = classifiedTextRepository.count();

        List<ClassifiedText> all = classifiedTextRepository.findAll();

        Map<String, Long> topicCount = new HashMap<>();

        for (ClassifiedText ct : all) {
            topicCount.put(
                    ct.getAssignedTopic(),
                    topicCount.getOrDefault(ct.getAssignedTopic(), 0L) + 1
            );
        }

        data.put("totalDocuments", totalDocs);
        data.put("totalChunks", totalChunks);
        data.put("topicDistribution", topicCount);

        return data;
    }
}