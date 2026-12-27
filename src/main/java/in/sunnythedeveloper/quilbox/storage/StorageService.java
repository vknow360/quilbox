package in.sunnythedeveloper.quilbox.storage;

import java.io.InputStream;

public interface StorageService {
    boolean upload(String storageKey, InputStream in);
    InputStream download(String storageKey);
    void delete(String storageKey);
}
