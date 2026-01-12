package com.example.englishservice.controller;

import com.example.englishservice.domain.model.Topic;
import com.example.englishservice.domain.model.Vocab;
import com.example.englishservice.repository.TopicRepo;
import com.example.englishservice.repository.VocabRepo;
import com.example.englishservice.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/topics")
@RequiredArgsConstructor
public class AdminTopicController {

    private final TopicRepo topicRepo;
    private final VocabRepo vocabRepo;
    private final CloudinaryService cloudinaryService;

    @GetMapping
    public String listTopics(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        model.addAttribute("pageTitle", "Topics");

        List<Topic> topics = topicRepo.findByChildIdIsNullOrderByMridAsc();
        Map<Long, List<Vocab>> vocabsByTopic = new HashMap<>();
        for (Topic topic : topics) {
            vocabsByTopic.put(topic.getMrid(), vocabRepo.findByTopicIdOrderByMridAsc(topic.getMrid()));
        }
        model.addAttribute("topics", topics);
        model.addAttribute("vocabsByTopic", vocabsByTopic);
        return "topics";
    }

    @PostMapping("/create")
    public String createTopic(
            @RequestParam("name") String name,
            @RequestParam(value = "words", required = false) String[] words,
            @RequestParam(value = "meanings", required = false) String[] meanings,
            @RequestParam(value = "imageUrls", required = false) String[] imageUrls,
            @RequestParam(value = "imageFiles", required = false) List<MultipartFile> imageFiles,
            RedirectAttributes redirectAttributes
    ) {
        if (!StringUtils.hasText(name)) {
            redirectAttributes.addFlashAttribute("error", "Topic name is required");
            return "redirect:/admin/topics";
        }

        Topic topic = new Topic();
        topic.setName(name.trim());
        topic.setType("default");
        topic.setChildId(null);
        topic.setUrl(null);
        topic = topicRepo.save(topic);

        List<Vocab> toSave = new ArrayList<>();

        int max = 0;
        if (words != null) max = Math.max(max, words.length);
        if (meanings != null) max = Math.max(max, meanings.length);
        if (imageUrls != null) max = Math.max(max, imageUrls.length);
        if (imageFiles != null) max = Math.max(max, imageFiles.size());

        for (int i = 0; i < max; i++) {
            String word = (words != null && i < words.length) ? words[i] : null;
            String meaning = (meanings != null && i < meanings.length) ? meanings[i] : null;
            String url = (imageUrls != null && i < imageUrls.length) ? imageUrls[i] : null;
            MultipartFile file = (imageFiles != null && i < imageFiles.size()) ? imageFiles.get(i) : null;

            if (!StringUtils.hasText(word) || !StringUtils.hasText(meaning)) {
                continue;
            }

            Vocab vocab = new Vocab();
            vocab.setWord(word.trim());
            vocab.setMeaning(meaning.trim());
            vocab.setTopicId(topic.getMrid());
            vocab.setType("default");

            String finalUrl = null;
            String publicId = null;
            if (file != null && !file.isEmpty()) {
                try {
                    CloudinaryService.CloudinaryUploadResult result =
                            cloudinaryService.uploadTopicVocabImage(topic.getMrid(), word, file);
                    finalUrl = result.secureUrl();
                    publicId = result.publicId();
                } catch (RuntimeException ex) {
                    redirectAttributes.addFlashAttribute("error", "Failed to upload image for vocab: " + word);
                }
            } else if (StringUtils.hasText(url)) {
                finalUrl = url.trim();
            }
            vocab.setUrl(finalUrl);
            vocab.setPublicId(publicId);
            toSave.add(vocab);
        }

        if (!toSave.isEmpty()) {
            vocabRepo.saveAll(toSave);
        }

        redirectAttributes.addFlashAttribute("success", "Created default topic successfully");
        return "redirect:/admin/topics";
    }

    @PostMapping("/update")
    public String updateTopic(
            @RequestParam("topicId") Long topicId,
            @RequestParam("name") String name,
            RedirectAttributes redirectAttributes
    ) {
        Topic topic = topicRepo.findById(topicId).orElse(null);
        if (topic == null || topic.getChildId() != null) {
            redirectAttributes.addFlashAttribute("error", "Default topic not found");
            return "redirect:/admin/topics";
        }
        if (!StringUtils.hasText(name)) {
            redirectAttributes.addFlashAttribute("error", "Topic name is required");
            return "redirect:/admin/topics";
        }
        topic.setName(name.trim());
        topicRepo.save(topic);
        redirectAttributes.addFlashAttribute("success", "Updated topic successfully");
        return "redirect:/admin/topics";
    }

    @PostMapping("/delete")
    public String deleteTopic(
            @RequestParam("topicId") Long topicId,
            RedirectAttributes redirectAttributes
    ) {
        Topic topic = topicRepo.findById(topicId).orElse(null);
        if (topic == null || topic.getChildId() != null) {
            redirectAttributes.addFlashAttribute("error", "Default topic not found");
            return "redirect:/admin/topics";
        }

        // Delete vocab images on Cloudinary, then vocabs and topic
        List<Vocab> vocabs = vocabRepo.findByTopicIdOrderByMridAsc(topicId);
        for (Vocab v : vocabs) {
            if (v.getPublicId() != null && !v.getPublicId().isBlank()) {
                cloudinaryService.deleteImage(v.getPublicId());
            }
        }
        if (!vocabs.isEmpty()) {
            vocabRepo.deleteAll(vocabs);
        }

        topicRepo.delete(topic);
        redirectAttributes.addFlashAttribute("success", "Deleted topic successfully");
        return "redirect:/admin/topics";
    }

    @PostMapping("/vocab/create")
    public String createVocab(
            @RequestParam("topicId") Long topicId,
            @RequestParam("word") String word,
            @RequestParam("meaning") String meaning,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes
    ) {
        Topic topic = topicRepo.findById(topicId).orElse(null);
        if (topic == null || topic.getChildId() != null) {
            redirectAttributes.addFlashAttribute("error", "Default topic not found");
            return "redirect:/admin/topics";
        }
        if (!StringUtils.hasText(word) || !StringUtils.hasText(meaning)) {
            redirectAttributes.addFlashAttribute("error", "Word and meaning are required");
            return "redirect:/admin/topics";
        }

        Vocab vocab = new Vocab();
        vocab.setTopicId(topicId);
        vocab.setWord(word.trim());
        vocab.setMeaning(meaning.trim());
        vocab.setType("default");

        String finalUrl = null;
        String publicId = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                CloudinaryService.CloudinaryUploadResult result =
                        cloudinaryService.uploadTopicVocabImage(topicId, word, imageFile);
                finalUrl = result.secureUrl();
                publicId = result.publicId();
            } catch (RuntimeException ex) {
                redirectAttributes.addFlashAttribute("error", "Failed to upload image for vocab: " + word);
            }
        } else if (StringUtils.hasText(imageUrl)) {
            finalUrl = imageUrl.trim();
        }
        vocab.setUrl(finalUrl);
        vocab.setPublicId(publicId);

        vocabRepo.save(vocab);
        redirectAttributes.addFlashAttribute("success", "Added vocab successfully");
        return "redirect:/admin/topics";
    }

    @PostMapping("/vocab/update")
    public String updateVocab(
            @RequestParam("vocabId") Long vocabId,
            @RequestParam("topicId") Long topicId,
            @RequestParam("word") String word,
            @RequestParam("meaning") String meaning,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes
    ) {
        Vocab vocab = vocabRepo.findById(vocabId).orElse(null);
        if (vocab == null || !topicId.equals(vocab.getTopicId())) {
            redirectAttributes.addFlashAttribute("error", "Vocab not found");
            return "redirect:/admin/topics";
        }
        if (!StringUtils.hasText(word) || !StringUtils.hasText(meaning)) {
            redirectAttributes.addFlashAttribute("error", "Word and meaning are required");
            return "redirect:/admin/topics";
        }

        vocab.setWord(word.trim());
        vocab.setMeaning(meaning.trim());

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                CloudinaryService.CloudinaryUploadResult result =
                        cloudinaryService.uploadTopicVocabImage(topicId, word, imageFile);
                if (vocab.getPublicId() != null && !vocab.getPublicId().isBlank()) {
                    cloudinaryService.deleteImage(vocab.getPublicId());
                }
                vocab.setUrl(result.secureUrl());
                vocab.setPublicId(result.publicId());
            } catch (RuntimeException ex) {
                redirectAttributes.addFlashAttribute("error", "Failed to upload image for vocab: " + word);
            }
        } else if (StringUtils.hasText(imageUrl)) {
            vocab.setUrl(imageUrl.trim());
            vocab.setPublicId(null);
        }

        vocabRepo.save(vocab);
        redirectAttributes.addFlashAttribute("success", "Updated vocab successfully");
        return "redirect:/admin/topics";
    }

    @PostMapping("/vocab/delete")
    public String deleteVocab(
            @RequestParam("vocabId") Long vocabId,
            RedirectAttributes redirectAttributes
    ) {
        Vocab vocab = vocabRepo.findById(vocabId).orElse(null);
        if (vocab == null) {
            redirectAttributes.addFlashAttribute("error", "Vocab not found");
            return "redirect:/admin/topics";
        }
        if (vocab.getPublicId() != null && !vocab.getPublicId().isBlank()) {
            cloudinaryService.deleteImage(vocab.getPublicId());
        }
        vocabRepo.delete(vocab);
        redirectAttributes.addFlashAttribute("success", "Deleted vocab successfully");
        return "redirect:/admin/topics";
    }
}
