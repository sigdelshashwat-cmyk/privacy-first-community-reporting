package com.community.reporting;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.http.CacheControl;

@RestController
public class PhotoController
{
    private final PhotoService photoService;

    public PhotoController(PhotoService photoService)
    {
        this.photoService = photoService;
    }

    @GetMapping("/admin/photos/{id}")
    public ResponseEntity<byte[]> getPhoto(
        @PathVariable Long id)
    {
        Photo photo = photoService.getPhoto(id);

        if (photo == null)
        {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
            .contentType(
                MediaType.parseMediaType(
                    photo.getContentType()))
            .cacheControl(CacheControl.noStore())
            .header("X-Content-Type-Options", "nosniff")
            .body(photo.getImageData());
    }
}