package com.attraction.hnk24cntt2dangthanhbinh_005.controller;

import com.attraction.hnk24cntt2dangthanhbinh_005.model.Attraction;
import com.attraction.hnk24cntt2dangthanhbinh_005.repository.AttractionRepository;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/attraction")
public class AttractionController {
    private static final String DEFAULT_IMAGE = "/resources/default-attraction.svg";
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png");
    private static final Path UPLOAD_ROOT = Paths.get(System.getProperty("user.home"), "attraction-uploads");
    private final AttractionRepository attractionRepository;

    public AttractionController(AttractionRepository attractionRepository) {
        this.attractionRepository = attractionRepository;
    }

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Attraction> attraction = attractionRepository.search(keyword);
        model.addAttribute("attractions", attraction);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "attraction-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Attraction attraction = new Attraction();
        attraction.setCoverImage(DEFAULT_IMAGE);
        model.addAttribute("attraction", attraction);
        model.addAttribute("pageTitle", "Thêm địa danh");
        model.addAttribute("isEdit", false);
        return "attraction-form";
    }

    @PostMapping("/new")
    public String create(
            @Valid @ModelAttribute("attraction") Attraction attraction,
            BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model) {

        if (hasImageValidationError(imageFile, bindingResult)) {
            return showFormError(model, "Thêm địa danh", false);
        }

        attraction.setCoverImage(storeImage(imageFile, DEFAULT_IMAGE));
        attractionRepository.save(attraction);
        return "redirect:/attraction";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Attraction attraction = attractionRepository.findById(id).orElse(null);
        if (attraction == null) {
            return "redirect:/attraction";
        }

        model.addAttribute("attraction", attraction);
        model.addAttribute("pageTitle", "cập nhật địa danh");
        model.addAttribute("isEdit", true);
        return "attraction-form";
    }

    @PostMapping("/{id}/edit")
    public String update(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("attraction") Attraction attraction,
            BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            Model model) {

        Attraction existing = attractionRepository.findById(id).orElse(null);
        if (existing == null) {
            return "redirect:/attraction";
        }

        attraction.setId(id);
        if (hasImageValidationError(imageFile, bindingResult)) {
            return showFormError(model, "Cập nhật địa danh", true);
        }

        attraction.setCoverImage(storeImage(imageFile, existing.getCoverImage()));
        attractionRepository.save(attraction);
        return "redirect:/attraction";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        attractionRepository.deleteById(id);
        return "redirect:/attraction";
    }

    private String showFormError(Model model, String pageTitle, boolean isEdit) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("isEdit", isEdit);
        return "attraction-form";
    }

    private boolean hasImageValidationError(MultipartFile imageFile, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return true;
        }

        if (imageFile == null || imageFile.isEmpty()) {
            return false;
        }

        String contentType = imageFile.getContentType();
        String extension = extractExtension(imageFile.getOriginalFilename() == null ? "" : imageFile.getOriginalFilename()).toLowerCase();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType) || !ALLOWED_EXTENSIONS.contains(extension)) {
            bindingResult.rejectValue("coverImage", "invalid.image", "Ảnh phải là file .jpg hoặc .png");
            return true;
        }

        return false;
    }

    private String storeImage(MultipartFile imageFile, String currentImagePath) {
        if (imageFile == null || imageFile.isEmpty()) {
            if (currentImagePath == null || currentImagePath.isBlank()) {
                return DEFAULT_IMAGE;
            }
            return currentImagePath;
        }

        try {
            Files.createDirectories(UPLOAD_ROOT);
            String originalName = imageFile.getOriginalFilename() == null ? "image" : imageFile.getOriginalFilename();
            String extension = extractExtension(originalName);
            String savedName = UUID.randomUUID() + extension;
            Path destination = UPLOAD_ROOT.resolve(savedName);

            try (InputStream inputStream = imageFile.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/" + savedName;
        } catch (IOException exception) {
            return currentImagePath == null || currentImagePath.isBlank() ? DEFAULT_IMAGE : currentImagePath;
        }
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex);
    }
}







