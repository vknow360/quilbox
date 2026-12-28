package in.sunnythedeveloper.quilbox.storage;

import java.io.InputStream;

public interface StorageService {
    void upload(String storageKey, InputStream in);
    InputStream download(String storageKey);
    void delete(String storageKey);
}
