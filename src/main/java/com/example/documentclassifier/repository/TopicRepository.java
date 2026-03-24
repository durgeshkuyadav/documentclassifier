package com.example.documentclassifier.repository;

import com.example.documentclassifier.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {
}