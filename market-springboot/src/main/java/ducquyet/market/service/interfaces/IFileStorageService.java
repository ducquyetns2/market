package ducquyet.market.service.interfaces;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

public interface IFileStorageService {
    void validate(MultipartFile file);
    boolean existFilename(String filename);
    String store(MultipartFile file);
    Path load(String filename);
    byte[] loadAsBytes(String filename);
    Resource loadAsResource(String filename);
    List<Path> loadAll();
    void delete(String filename);
    void deleteAll();
}
