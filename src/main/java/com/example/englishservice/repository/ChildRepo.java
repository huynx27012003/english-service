package com.example.englishservice.repository;

import com.example.englishservice.domain.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChildRepo extends JpaRepository<Child, Long> {
    List<Child> findByParentIdOrderByMridAsc(Long parentId);
    boolean existsByParentIdAndFullName(Long parentId, String fullName);

}
