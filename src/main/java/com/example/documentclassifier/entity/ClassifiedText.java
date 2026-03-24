package com.example.documentclassifier.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "classified_text")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassifiedText {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long documentId;

    @Column(columnDefinition = "TEXT")
    private String textChunk;

    private String assignedTopic;

    private double confidence;
}