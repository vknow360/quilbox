package in.sunnythedeveloper.quilbox.storage;

import org.springframework.stereotype.Component;

import java.io.*;

@Component
public class LocalStorage implements StorageService{
    private final File dir;

    public LocalStorage() {
        this.dir = new File("E:\\SpringBoot\\quilbox\\data");
        boolean ignore = dir.mkdirs();
    }


    @Override
    public boolean upload(String storageKey, InputStream in) {
        File out = new File(dir, storageKey);
        try (FileOutputStream fout = new FileOutputStream(out)) {
            byte[] buffer = new byte[8192];
            int n;
            while((n = in.read(buffer)) != -1) {
                fout.write(buffer, 0, n);
            }
            return true;
        }catch (IOException ex) {
            ex.printStackTrace();
            boolean ignore = out.delete();
        }
        return false;
    }

    @Override
    public InputStream download(String storageKey) {
        try {
            File file = new File(dir, storageKey);
            if(!file.exists()) return null;
            return new FileInputStream(file);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    @Override
    public void delete(String storageKey) {
        File file = new File(dir, storageKey);
        file.delete();
    }
}
