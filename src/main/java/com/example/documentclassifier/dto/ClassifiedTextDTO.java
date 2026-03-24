package com.example.documentclassifier.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClassifiedTextDTO {

    private String text;
    private String assignedTopic;
    private double confidence;
}