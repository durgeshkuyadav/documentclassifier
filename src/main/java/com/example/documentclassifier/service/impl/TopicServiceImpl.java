package com.example.documentclassifier.service.impl;

import com.example.documentclassifier.entity.Topic;
import com.example.documentclassifier.repository.TopicRepository;
import com.example.documentclassifier.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TopicServiceImpl implements TopicService {

    @Autowired
    private TopicRepository topicRepository;

    @Override
    public Topic addTopic(Topic topic) {
        return topicRepository.save(topic);
    }
}