package in.sunnythedeveloper.quilbox.service;

import in.sunnythedeveloper.quilbox.entity.QuilFile;
import in.sunnythedeveloper.quilbox.entity.dto.QuilFileDownload;
import in.sunnythedeveloper.quilbox.entity.dto.QuilFileMetadata;
import in.sunnythedeveloper.quilbox.repo.QuilFileRepository;
import in.sunnythedeveloper.quilbox.storage.StorageService;
import lombok.RequiredArgsConstructor;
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
        String key = UUID.randomUUID().toString();
        try (InputStream in = ip.getInputStream()) {
            boolean uploaded = storage.upload(key, in);
            if (uploaded) {
                QuilFile file = new QuilFile();
                file.setContentSize(ip.getSize());
                file.setStorageKey(key);
                file.setContentType(Objects.requireNonNullElse(ip.getContentType(), "application/octet-stream"));
                file.setFilename(ip.getOriginalFilename());
                QuilFile saved = repo.save(file);
                return new QuilFileMetadata(saved.getId(), saved.getFilename(), saved.getContentType(), saved.getContentSize());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            storage.delete(key);
        }
        return null;
    }

    public QuilFileMetadata getById(UUID id) {
        Optional<QuilFile> res = repo.findById(id);
        if(res.isEmpty()) {
            return null;
        }
        QuilFile file = res.get();
        return new QuilFileMetadata(file.getId(), file.getFilename(), file.getContentType(), file.getContentSize());
    }

    public QuilFileDownload download(UUID id) {
        Optional<QuilFile> res = repo.findById(id);
        if(res.isEmpty()) {
            return null;
        }
        QuilFile file = res.get();
        return new QuilFileDownload(
                new QuilFileMetadata(file.getId(), file.getFilename(), file.getContentType(), file.getContentSize()),
                storage.download(file.getStorageKey()));
    }
}
