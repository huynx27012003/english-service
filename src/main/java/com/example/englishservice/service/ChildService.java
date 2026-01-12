package com.example.englishservice.service;

import com.example.englishservice.domain.response.ChildResponse;
import com.example.englishservice.domain.model.Child;
import com.example.englishservice.domain.request.ChildRequest;
import com.example.englishservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChildService {
    private final ChildVocabRepo childVocabRepo;
    private final ChildRepo childRepo;
    public List<ChildResponse> getChildrenByParentId(Long parentId) {
        List<Child> childs = childRepo.findByParentIdOrderByMridAsc(parentId);
        return childs.stream().map(child -> ChildResponse.builder()
                .mrid(child.getMrid())
                .fullName(child.getFullName())
                .profileUrl(child.getProfileUrl())
                .cloudinaryPublicId(child.getCloudinaryPublicId())
                .candyNumber(child.getCandyNumber())
                .createdDate(child.getCreatedDate())
                .build()).toList();
    }
     public boolean doesChildExist(Long parentId, String fullName) {
        return childRepo.existsByParentIdAndFullName(parentId, fullName);
    }
    public Child addChild(Long parentId, ChildRequest childRequest) {
        if( doesChildExist(parentId, childRequest.getFullName())) {
            throw new IllegalArgumentException("Child with the same parentId and fullName already exists.");

        }
        Child child = new Child();
        child.setFullName(childRequest.getFullName());
        child.setParentId(parentId);
        child.setDob(childRequest.getDob());
        child.setCandyNumber(0);
        return childRepo.save(child);
    }

    public Child addCandy(Long childId, int candyNumber) {
        Child child = childRepo.findById(childId)
                .orElseThrow(() -> new IllegalArgumentException("Child not found"));
        int current = child.getCandyNumber() != null ? child.getCandyNumber() : 0;
        int delta = Math.max(candyNumber, 0);
        child.setCandyNumber(current + delta);
        return childRepo.save(child);
    }

    public Child subtractCandy(Long childId, int candyNumber) {
        Child child = childRepo.findById(childId)
                .orElseThrow(() -> new IllegalArgumentException("Child not found"));
        int current = child.getCandyNumber() != null ? child.getCandyNumber() : 0;
        int delta = Math.max(candyNumber, 0);
        int updated = current - delta;
        if (updated < 0) {
            updated = 0;
        }
        child.setCandyNumber(updated);
        return childRepo.save(child);
    }
}
