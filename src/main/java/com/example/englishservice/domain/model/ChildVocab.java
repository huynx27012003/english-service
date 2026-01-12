package com.example.englishservice.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "child_vocab")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChildVocab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mrid;

    @Column(name = "child_id", nullable = false)
    private Long childId;

    @Column(name = "vocab_id", nullable = false)
    private Long vocabId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", referencedColumnName = "mrid", insertable = false, updatable = false)
    private Child child;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocab_id", referencedColumnName = "mrid", insertable = false, updatable = false)
    private Vocab vocab;
}
