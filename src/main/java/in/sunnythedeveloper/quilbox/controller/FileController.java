package in.sunnythedeveloper.quilbox.controller;

import in.sunnythedeveloper.quilbox.entity.dto.QuilFileDownload;
import in.sunnythedeveloper.quilbox.entity.dto.QuilFileMetadata;
import in.sunnythedeveloper.quilbox.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping
    public ResponseEntity<Object> upload(@RequestParam("file")MultipartFile file) {
        if (file.isEmpty()) return ResponseEntity.badRequest().build();
        QuilFileMetadata saved = fileService.save(file);
        if (saved == null) return ResponseEntity.internalServerError().build();
        return ResponseEntity.created(URI.create("/api/v1/files/" + saved.id())).body(saved);
    }

    @GetMapping
    public List<QuilFileMetadata> list() {
        return fileService.list();
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuilFileMetadata> getMetadata(@PathVariable("id") UUID id) {
        QuilFileMetadata metadata = fileService.getById(id);
        if (metadata == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(metadata);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<StreamingResponseBody> download(@PathVariable("id") UUID id) {
        QuilFileDownload dl = fileService.
                download(id);
        if (dl == null || dl.in() == null) return ResponseEntity.notFound().build();
        StreamingResponseBody responseBody = out -> {
            try (InputStream in = dl.in()) {
                in.transferTo(out);
            }
        };
        return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(dl.metadata().contentType()))
                .contentLength(dl.metadata().contentSize())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(dl.metadata().filename()).build().toString())
                .body(responseBody);
    }
}
