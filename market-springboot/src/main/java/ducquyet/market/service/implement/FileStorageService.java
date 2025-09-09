package ducquyet.market.service.implement;

import ducquyet.market.exception.FileNotValidException;
import ducquyet.market.exception.FileResourceNotFoundException;
import ducquyet.market.service.interfaces.IFileStorageService;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Component
public class FileStorageService implements IFileStorageService {
    private final Path rootLocation;
    private final List<String> ALLOWED_FILE_TYPES = List.of("image/jpg","image/jpeg", "image/png", "image/gif", "image/webp");
    @Value("${variables.file.upload.max-file-size}")
    private long MAX_FILE_SIZE;

    @SneakyThrows
    public FileStorageService(@Value("${variables.file.upload.storage.location}") String location) {
        rootLocation= Paths.get(location);
        Files.createDirectories(rootLocation);
    }

    @Override
    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileResourceNotFoundException("file not found");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new FileNotValidException("file too large");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_FILE_TYPES.contains(contentType)) {
            throw new FileNotValidException("accept only image");
        }
    }

    @Override
    public boolean existFilename(String filename) {
        if (filename == null || filename.isBlank()) return false;
        return load(filename).toFile().exists();
    }

    @Override
    @SneakyThrows
    public String store(MultipartFile file) {
        validate(file);
        String newFilename=generateUniqueFilename(file.getOriginalFilename());
        Path filePath=rootLocation.resolve(newFilename);
        file.transferTo(filePath);
        return newFilename;
    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    @SneakyThrows
    public byte[] loadAsBytes(String filename) {
        if(!existFilename(filename)) {
            throw new FileResourceNotFoundException(filename +" not exist");
        }
        return Files.readAllBytes(load(filename));
    }

    @Override
    @SneakyThrows
    public Resource loadAsResource(String filename) {
        UrlResource resource = new UrlResource(load(filename).toUri());
        if (resource.exists() && resource.isReadable()) {
            return resource;
        }
        return null;
    }

    @Override
    @SneakyThrows
    public List<Path> loadAll() {
        try (Stream<Path> paths = Files.walk(rootLocation, 1)) {
            return paths.toList();
        }
    }

    @Override
    @SneakyThrows
    public void delete(String filename) {
        if (!existFilename(filename)) {
            throw new FileResourceNotFoundException(filename + " not found");
        }
        Files.delete(load(filename));
    }

    @Override
    @SneakyThrows
    public void deleteAll() {
        if(Files.exists(rootLocation)) {
            FileSystemUtils.deleteRecursively(rootLocation);
        }
    }

    private String getFileExtension(String filename) {
        return Optional.ofNullable(filename)
                .filter(f -> f.contains("."))
                .map(f -> f.substring(f.lastIndexOf(".") + 1))
                .orElse("");
    }

    private String generateUniqueFilename(String filename) {
        String fileExtension = getFileExtension(filename);
        if (fileExtension.isEmpty()) {
            return UUID.randomUUID().toString();
        }
        return UUID.randomUUID() + "." + fileExtension;
    }
}
