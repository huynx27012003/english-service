package com.example.englishservice.repository;

public interface ChildTopicProgressProjection {
    Long getTopicId();
    String getTopicName();
    String getTopicType();
    Integer getTotalVocab();
    Integer getWordCompleted();
}
