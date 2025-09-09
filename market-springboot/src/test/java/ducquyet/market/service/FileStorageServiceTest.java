package ducquyet.market.service;

import ducquyet.market.exception.FileNotValidException;
import ducquyet.market.exception.FileResourceNotFoundException;
import ducquyet.market.service.implement.FileStorageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FileStorageServiceTest {
    Path tempPath;
    FileStorageService fileStorageService;
    @Mock
    MultipartFile mockFile;
    MockMultipartFile file;
    @BeforeEach
    void setUp() throws IOException {
        byte[] content="content".getBytes();
        tempPath=Files.createTempDirectory("file-storage-test");
        fileStorageService=new FileStorageService(tempPath.toString());
        file=new MockMultipartFile("photo","photo.png","image/png",content);
        ReflectionTestUtils.setField(fileStorageService,"MAX_FILE_SIZE",1024L * 1024L);
    }
    @AfterEach
    void clear() throws IOException {
        FileSystemUtils.deleteRecursively(tempPath);
    }
    @Test
    void testValidate_fileIsEmpty_throwsException() {
        when(mockFile.isEmpty()).thenReturn(true);
        var exception=Assertions.assertThrows(FileResourceNotFoundException.class,() -> {
            fileStorageService.validate(mockFile);
        });
        assertEquals("file not found",exception.getMessage());
    }
    @Test
    void testValidate_fileTooLarge_then_throwsException() {
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getSize()).thenReturn(3* 1024L * 1024L);
        var exception=Assertions.assertThrows(FileNotValidException.class,() -> {
            fileStorageService.validate(mockFile);
        } );
        assertEquals("file too large",exception.getMessage());

    }
    @Test
    void testValidate_fileContent_notValid_then_throwsException() {
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getSize()).thenReturn(1024L * 1024L);
        when(mockFile.getContentType()).thenReturn("application/json");
        Exception exception=Assertions.assertThrows(FileNotValidException.class,() -> {
            fileStorageService.validate(mockFile);
        } );
        assertEquals("accept only image",exception.getMessage());
    }
    @Test
    void testValidate_file_valid_passes() {
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getSize()).thenReturn(1024L * 1024L);
        when(mockFile.getContentType()).thenReturn("image/jpg");
        assertDoesNotThrow(() -> {
            fileStorageService.validate(mockFile);
        });
    }
    @Test
    void testExistFilename_filename_blank() {
        boolean result= fileStorageService.existFilename("    ");
        assertFalse(result);
    }
    @Test
    void testExistFilename_filename_notExist() {
        boolean result= fileStorageService.existFilename("notFound");
        assertFalse(result);
    }
    @Test
    void testExistFilename_filename_existed() throws IOException {
        String filename="test1.pgn";
        Files.writeString(tempPath.resolve(filename), "test");
        boolean result= fileStorageService.existFilename("test1.pgn");
        assertTrue(result);
    }
    @Test
    void testGetFileExtension_filename_blank() {
        String extension=ReflectionTestUtils.invokeMethod(fileStorageService,"getFileExtension","     ");
        assertEquals("",extension);
    }
    @Test
    void testGetFileExtension_filename_image() {
        String extension=ReflectionTestUtils.invokeMethod(fileStorageService,"getFileExtension","photo.png");
        assertEquals("png",extension);
    }
    @Test
    void testGenerateUniqueFilename_filename_blank() {
        String uniqueFilename=ReflectionTestUtils.invokeMethod(fileStorageService,"generateUniqueFilename","photo");
        assertNotNull(uniqueFilename);
    }
    @Test
    void testGenerateUniqueFilename_filename_image() {
        String uniqueFilename=ReflectionTestUtils.invokeMethod(fileStorageService,"generateUniqueFilename","photo.jpg");
        assertNotNull(uniqueFilename);
        assertTrue(uniqueFilename.endsWith(".jpg"));
    }
    @Test
    void testStore_validImage_then_successfully() throws IOException {
        String newFilename=fileStorageService.store(file);
        Path newFilePath=tempPath.resolve(newFilename);
        assertFalse(newFilename.isEmpty());
        assertTrue(Files.exists(newFilePath));
        assertArrayEquals(file.getBytes(),Files.readAllBytes(newFilePath));
    }
    @Test
    void testLoadAsResource_filename_notExisted() {
        String filename="photo.pgn";
        Resource resource= fileStorageService.loadAsResource(filename);
        assertNull(resource);
    }
    @Test
    void testLoadAsResource_filename_Existed() throws IOException {
        String filename="photo.pgn";
        Files.write(tempPath.resolve(filename),"content".getBytes());
        Resource resource= fileStorageService.loadAsResource(filename);
        assertNotNull(resource);
    }
    @Test
    void testLoadAll_dir_empty_returns_ListOfPath_withOnlyRootPath() {
        List<Path> pathList=fileStorageService.loadAll();
        assertEquals(1,pathList.size());
        assertEquals(tempPath,pathList.getFirst());
    }
    @Test
    void testLoadAll_returns_AllListOfPath() throws IOException {
        String file1="file1.pgn";
        String file2="file2.pgn";
        Files.write(tempPath.resolve(file1),"file1".getBytes());
        Files.write(tempPath.resolve(file2),"file2".getBytes());
        List<Path> pathList=fileStorageService.loadAll();
        assertFalse(pathList.isEmpty());
        assertTrue(pathList.size() >= 2);
        assertTrue(pathList.stream().anyMatch(path -> path.getFileName().toString().equals("file1.pgn")));
    }
}
