package uz.pdp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.dto.response.ApiResponse;
import uz.pdp.exception.BadRequestException;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
public class FileUploadController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<String>>> uploadImages(
            @RequestParam("files") MultipartFile[] files) throws IOException {

        if (files == null || files.length == 0) {
            throw new BadRequestException("Kamida 1 ta rasm tanlang");
        }
        if (files.length > 5) {
            throw new BadRequestException("Maksimal 5 tagacha rasm yuklash mumkin");
        }

        List<String> names = new ArrayList<>();
        for (MultipartFile file : files) {
            names.add(imageName(file));
        }
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            urls.add(store(files[i], names.get(i)));
        }
        return ResponseEntity.ok(ApiResponse.success("Rasmlar yuklandi", urls));
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> uploadAvatar(
            @RequestParam("file") MultipartFile file) throws IOException {

        String url = store(file, "avatar_" + imageName(file));
        return ResponseEntity.ok(ApiResponse.success("Profil rasmi yuklandi", url));
    }

    private String imageName(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Rasm faylini tanlang");
        }
        byte[] header;
        try (var input = file.getInputStream()) {
            header = input.readNBytes(16);
        }
        String hex = java.util.HexFormat.of().formatHex(header);
        String extension;
        if (hex.startsWith("ffd8ff")) {
            extension = ".jpg";
        } else if (hex.startsWith("89504e470d0a1a0a")) {
            extension = ".png";
        } else if (hex.startsWith("52494646") && hex.startsWith("57454250565038", 16)) {
            extension = ".webp";
        } else {
            throw new BadRequestException("Faqat JPG, PNG yoki WEBP rasmlarini yuklang");
        }
        return UUID.randomUUID() + extension;
    }

    private String store(MultipartFile file, String name) throws IOException {
        Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        try (var input = file.getInputStream()) {
            Files.copy(input, directory.resolve(name));
        }
        return "/uploads/" + name;
    }
}
