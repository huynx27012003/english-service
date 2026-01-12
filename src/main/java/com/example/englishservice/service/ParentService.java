package com.example.englishservice.service;

import com.example.englishservice.domain.model.Child;
import com.example.englishservice.repository.ChildRepo;
import com.example.englishservice.repository.ParentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParentService {
    private final ParentRepo parentRepo;

}
