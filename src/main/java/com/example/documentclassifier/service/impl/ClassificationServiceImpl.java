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

        //  1. Validate document
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));

        String text = document.getOriginalText();

        //  2. Check empty document
        if (text == null || text.trim().isEmpty()) {
            throw new RuntimeException("Document is empty");
        }

        //  3. Remove old classification (avoid duplicates)
        classifiedTextRepository.deleteByDocumentId(documentId);

        //  4. Split sentences
        String[] sentences = text.split("[.!?]");

        List<Topic> topics = topicRepository.findAll();

        //  5. Check topics exist
        if (topics.isEmpty()) {
            throw new RuntimeException("No topics available for classification");
        }

        for (String sentence : sentences) {

            if (sentence.trim().isEmpty()) continue;

            String cleanSentence = sentence.trim().toLowerCase();

            String bestTopic = "UNCLASSIFIED";
            int maxScore = 0;
            int bestKeywordCount = 0;

            //  6. Advanced scoring logic
            for (Topic topic : topics) {

                String[] keywords = topic.getKeywords().split(",");

                int score = 0;

                for (String keyword : keywords) {

                    String word = keyword.trim().toLowerCase();

                    if (cleanSentence.contains(word)) {
                        score += 2; // exact match
                    } else if (word.length() > 3 &&
                            cleanSentence.contains(word.substring(0, 3))) {
                        score += 1; // partial match
                    }
                }

                if (score > maxScore) {
                    maxScore = score;
                    bestTopic = topic.getTitle();
                    bestKeywordCount = keywords.length;
                }
            }

            //  7. Confidence calculation
            double confidence = (maxScore == 0 || bestKeywordCount == 0)
                    ? 0.0
                    : (double) maxScore / bestKeywordCount;

            //  8. Save result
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

    private void processBatch(List<String> sentences, List<Topic> topics, Long documentId) {

        for (String sentence : sentences) {

            String cleanSentence = sentence.trim().toLowerCase();

            String bestTopic = "UNCLASSIFIED";
            int maxScore = 0;
            int bestKeywordCount = 0;

            for (Topic topic : topics) {

                String[] keywords = topic.getKeywords().split(",");
                int score = 0;

                for (String keyword : keywords) {

                    String word = keyword.trim().toLowerCase();

                    if (cleanSentence.contains(word)) {
                        score += 2;
                    } else if (word.length() > 3 &&
                            cleanSentence.contains(word.substring(0, 3))) {
                        score += 1;
                    }
                }

                if (score > maxScore) {
                    maxScore = score;
                    bestTopic = topic.getTitle();
                    bestKeywordCount = keywords.length;
                }
            }

            double confidence = (maxScore == 0 || bestKeywordCount == 0)
                    ? 0.0
                    : (double) maxScore / bestKeywordCount;

            ClassifiedText result = new ClassifiedText();
            result.setDocumentId(documentId);
            result.setTextChunk(sentence.trim());
            result.setAssignedTopic(bestTopic);
            result.setConfidence(confidence);

            classifiedTextRepository.save(result);
        }
    }
}