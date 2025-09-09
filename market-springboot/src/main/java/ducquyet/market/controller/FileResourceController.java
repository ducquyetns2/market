package ducquyet.market.controller;

import ducquyet.market.service.interfaces.IFileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/files")
@RequiredArgsConstructor
public class FileResourceController {
    private final IFileStorageService fileStorageService;

    @GetMapping("{filename}")
    public ResponseEntity<byte[]> readAsBytes(@PathVariable String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(fileStorageService.loadAsBytes(filename));
    }

    @GetMapping("{filename}/download")
    public ResponseEntity<Resource> readAsResource(@PathVariable String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + "\"")
                .body(fileStorageService.loadAsResource(filename));
    }
}
