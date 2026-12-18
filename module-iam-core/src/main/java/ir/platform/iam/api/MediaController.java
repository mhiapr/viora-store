package ir.platform.iam.api;

import ir.platform.iam.application.MediaStorageService;
import ir.platform.iam.contracts.dto.MediaUploadResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MediaController {

    private final MediaStorageService storage;

    public MediaController(MediaStorageService storage) {
        this.storage = storage;
    }

    @PostMapping("/api/media/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MediaUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.of(new MediaUploadResponse(storage.store(file)));
    }

    @GetMapping("/media/{name}")
    public ResponseEntity<Resource> get(@PathVariable String name) {
        Resource resource = storage.load(name);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=604800")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
