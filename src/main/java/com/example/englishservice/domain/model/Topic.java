package com.example.englishservice.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="topic")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
    public class Topic {
    @Id
    @Column(name="mrid", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mrid;
    @Column(name="name", nullable = false)
    private String name;
    @Column(name="type")
    private String type;
    @Column(name = "child_id")
    private Long childId;
    @Column(name = "url")
    private String url;
}
