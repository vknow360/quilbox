package in.sunnythedeveloper.quilbox.service;

import in.sunnythedeveloper.quilbox.entity.QuilFile;
import in.sunnythedeveloper.quilbox.entity.dto.QuilFileDownload;
import in.sunnythedeveloper.quilbox.entity.dto.QuilFileMetadata;
import in.sunnythedeveloper.quilbox.exception.FileNotFoundException;
import in.sunnythedeveloper.quilbox.exception.StorageException;
import in.sunnythedeveloper.quilbox.repo.QuilFileRepository;
import in.sunnythedeveloper.quilbox.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {
    private final QuilFileRepository repo;
    private final StorageService storage;

    public List<QuilFileMetadata> list() {
        List<QuilFile> files = repo.findAll();
        return files.stream().map(q -> new QuilFileMetadata(
                q.getId(),
                q.getFilename(),
                q.getContentType(),
                q.getContentSize()
        )).toList();
    }

    public QuilFileMetadata save(MultipartFile ip) {
        if(ip.getSize() == 0) throw new IllegalArgumentException("File cannot be empty");
        String key = UUID.randomUUID().toString();
        try (InputStream in = ip.getInputStream()) {
            storage.upload(key, in);
            QuilFile file = new QuilFile();
            file.setContentSize(ip.getSize());
            file.setStorageKey(key);
            file.setContentType(Objects.requireNonNullElse(ip.getContentType(), "application/octet-stream"));
            String raw =
                    Objects.requireNonNullElse(ip.getOriginalFilename(), "unnamed");
            int lastSep = Math.max(raw.lastIndexOf('/'),
                    raw.lastIndexOf('\\'));
            String clean = lastSep >= 0 ?
                    raw.substring(lastSep + 1) : raw;
            file.setFilename(clean.isBlank() ? "unnamed"
                    : clean);
            QuilFile saved = repo.save(file);
            return new QuilFileMetadata(saved.getId(), saved.getFilename(), saved.getContentType(), saved.getContentSize());
        } catch (Exception ex) {
            storage.delete(key);
            throw new StorageException("Unable to save file to storage", ex);
        }
    }

    public QuilFileMetadata getById(UUID id) {
        Optional<QuilFile> res = repo.findById(id);
        if(res.isEmpty()) {
            throw new FileNotFoundException("File does not exist");
        }
        QuilFile file = res.get();
        return new QuilFileMetadata(file.getId(), file.getFilename(), file.getContentType(), file.getContentSize());
    }

    public QuilFileDownload download(UUID id) {
        Optional<QuilFile> res = repo.findById(id);
        if(res.isEmpty()) {
            throw new FileNotFoundException("File does not exist");
        }
        QuilFile file = res.get();
        return new QuilFileDownload(
                new QuilFileMetadata(file.getId(), file.getFilename(), file.getContentType(), file.getContentSize()),
                storage.download(file.getStorageKey()));
    }
}
