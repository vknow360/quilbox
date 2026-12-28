package in.sunnythedeveloper.quilbox.storage;

import in.sunnythedeveloper.quilbox.exception.FileNotFoundException;
import in.sunnythedeveloper.quilbox.exception.StorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;

@Component
public class LocalStorage implements StorageService{
    private final File dir;

    public LocalStorage(@Value("${quilbox.storage.root}") String root) {
        this.dir = new File(root);
        boolean ignore = dir.mkdirs();
    }


    @Override
    public void upload(String storageKey, InputStream in) {
        File out = new File(dir, storageKey);
        try (FileOutputStream fout = new FileOutputStream(out)) {
            byte[] buffer = new byte[8192];
            int n;
            while((n = in.read(buffer)) != -1) {
                fout.write(buffer, 0, n);
            }
        }catch (IOException ex) {
            boolean ignore = out.delete();
            throw new StorageException("Unable to save file to storage", ex);
        }
    }

    @Override
    public InputStream download(String storageKey) {
        try {
            File file = new File(dir, storageKey);
            if(!file.exists()) throw new FileNotFoundException("File does not exist");
            return new FileInputStream(file);
        } catch (IOException ex) {
            throw new StorageException("Unable to get file from storage", ex);
        }
    }

    @Override
    public void delete(String storageKey) {
        File file = new File(dir, storageKey);
        file.delete();
    }
}
