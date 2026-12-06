package com.community.reporting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PhotoServiceTest
{
    private PhotoService photoService;

    @BeforeEach
    void setUp()
    {
        PhotoRepository repository =
            mock(PhotoRepository.class);

        photoService = new PhotoService(repository);
    }

    private MockMultipartFile createValidPhoto()
        throws Exception
    {
        BufferedImage image = new BufferedImage(
            100, 100, BufferedImage.TYPE_INT_RGB);

        ByteArrayOutputStream output =
            new ByteArrayOutputStream();

        ImageIO.write(image, "png", output);

        return new MockMultipartFile(
            "photos",
            "test.png",
            "image/png",
            output.toByteArray()
        );
    }

    @Test
    void testValidPhoto() throws Exception
    {
        List<Photo> photos = photoService.preparePhotos(
            new MultipartFile[]{createValidPhoto()}
        );

        assertEquals(1, photos.size());
        assertEquals("image/png",
            photos.get(0).getContentType());
    }

    @Test
    void testNoPhotos()
    {
        List<Photo> photos =
            photoService.preparePhotos(null);

        assertTrue(photos.isEmpty());
    }

    @Test
    void testInvalidFile()
    {
        MockMultipartFile file = new MockMultipartFile(
            "photos",
            "document.pdf",
            "application/pdf",
            "Invalid image content".getBytes()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> photoService.preparePhotos(
                new MultipartFile[]{file})
        );
    }

    @Test
    void testFakeImage()
    {
        MockMultipartFile file = new MockMultipartFile(
            "photos",
            "fake.png",
            "image/png",
            "This is not an image".getBytes()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> photoService.preparePhotos(
                new MultipartFile[]{file})
        );
    }

    @Test
    void testOversizedPhoto()
    {
        byte[] largeFile = new byte[6 * 1024 * 1024];

        MockMultipartFile file = new MockMultipartFile(
            "photos",
            "large.png",
            "image/png",
            largeFile
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> photoService.preparePhotos(
                new MultipartFile[]{file})
        );
    }

    @Test
    void testFivePhotos() throws Exception
    {
        MultipartFile[] files = new MultipartFile[5];

        for (int i = 0; i < files.length; i++)
        {
            files[i] = createValidPhoto();
        }

        assertEquals(
            5, photoService.preparePhotos(files).size()
        );
    }

    @Test
    void testMoreThanFivePhotos() throws Exception
    {
        MultipartFile[] files = new MultipartFile[6];

        for (int i = 0; i < files.length; i++)
        {
            files[i] = createValidPhoto();
        }

        assertThrows(
            IllegalArgumentException.class,
            () -> photoService.preparePhotos(files)
        );
    }
    @Test
void testMetadataRemoval() throws Exception
{
    BufferedImage image = new BufferedImage(
        100, 100, BufferedImage.TYPE_INT_RGB
    );

    var writer = ImageIO
        .getImageWritersByFormatName("png").next();

    var metadata = writer.getDefaultImageMetadata(
        new javax.imageio.ImageTypeSpecifier(image),
        writer.getDefaultWriteParam()
    );

    String format = "javax_imageio_png_1.0";

    var root = new javax.imageio.metadata.IIOMetadataNode(
        format
    );

    var text = new javax.imageio.metadata.IIOMetadataNode(
        "tEXt"
    );

    var entry = new javax.imageio.metadata.IIOMetadataNode(
        "tEXtEntry"
    );

    entry.setAttribute("keyword", "Author");
    entry.setAttribute("value", "PrivateUserInformation");

    text.appendChild(entry);
    root.appendChild(text);

    metadata.mergeTree(format, root);

    ByteArrayOutputStream output =
        new ByteArrayOutputStream();

    try (var stream =
        ImageIO.createImageOutputStream(output))
    {
        writer.setOutput(stream);

        writer.write(
            null,
            new javax.imageio.IIOImage(
                image, null, metadata
            ),
            writer.getDefaultWriteParam()
        );
    }
    finally
    {
        writer.dispose();
    }

    byte[] original = output.toByteArray();

    assertTrue(
        new String(original,
            java.nio.charset.StandardCharsets.ISO_8859_1)
            .contains("PrivateUserInformation")
    );

    MockMultipartFile file = new MockMultipartFile(
        "photos",
        "metadata.png",
        "image/png",
        original
    );

    List<Photo> photos = photoService.preparePhotos(
        new MultipartFile[]{file}
    );

    assertEquals(1, photos.size());

    byte[] cleaned = photos.get(0).getImageData();

    assertFalse(
        new String(cleaned,
            java.nio.charset.StandardCharsets.ISO_8859_1)
            .contains("PrivateUserInformation")
    );

    assertNotNull(
        ImageIO.read(new java.io.ByteArrayInputStream(cleaned))
    );
}
}