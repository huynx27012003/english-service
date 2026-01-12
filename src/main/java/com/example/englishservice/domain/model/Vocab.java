package com.example.englishservice.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="vocab")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vocab {
    @Id
    @Column(name="mrid", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mrid;
    @Column(name="word", nullable = false)
    private String word;
    @Column(name="meaning", nullable = false)
    private String meaning;
    @Column(name="url")
    private String url;
    @Column(name="public_id")
    private String publicId;
    @Column(name="topic_id", nullable = false)
    private Long topicId;
    @Column(name="type")
    private String type;
    @Column(name="sound_url")
    private String soundUrl;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", referencedColumnName = "mrid", insertable = false, updatable = false)
    private Topic topic;
}
