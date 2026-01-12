package com.example.englishservice.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name="child")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Child {
    @Id
    @Column(name="mrid", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mrid;

    @Column(name="parent_id", nullable = false)
    private Long parentId;
    @Column(name="full_name")
    private String fullName;

    @Column(name="profile_url")
    private String profileUrl;

    @Column(name="cloudinary_public_id")
    private String cloudinaryPublicId;

    @Column(name="dob")
    private Integer dob;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @Column(name="candy_number")
    private Integer candyNumber = 0;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", referencedColumnName = "mrid", insertable = false, updatable = false)
    @JsonIgnore
    private Parent parent;

    @PrePersist
    public void prePersist() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
    }
}
