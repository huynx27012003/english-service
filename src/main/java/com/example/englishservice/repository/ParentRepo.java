package com.example.englishservice.repository;

import com.example.englishservice.domain.model.Parent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ParentRepo extends JpaRepository<Parent, Long> {
    Parent findByUsername(String username);
    Parent findByEmail(String email);

    @Query(value = "SELECT CASE WHEN COUNT(*)>0 THEN true ELSE false END FROM public.\"user\" u WHERE u.username = :username", nativeQuery = true)
    boolean existsByUsername(@Param("username") String username);
}
