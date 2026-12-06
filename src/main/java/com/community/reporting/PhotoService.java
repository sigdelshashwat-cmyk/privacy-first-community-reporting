package com.community.reporting;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

@Service
public class PhotoService
{
    private final PhotoRepository photoRepository;

    private static final int MAX_PHOTOS = 5;
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private static final int MAX_DIMENSION = 5000;

    public PhotoService(PhotoRepository photoRepository)
    {
        this.photoRepository = photoRepository;
    }

    public List<Photo> preparePhotos(MultipartFile[] files)
    {
        List<Photo> photos = new ArrayList<>();

        if (files == null)
        {
            return photos;
        }

        for (MultipartFile file : files)
        {
            if (file == null || file.isEmpty())
            {
                continue;
            }

            if (photos.size() >= MAX_PHOTOS)
            {
                throw new IllegalArgumentException(
                    "A maximum of five photos is allowed");
            }

            photos.add(sanitizePhoto(file));
        }

        return photos;
    }

    private Photo sanitizePhoto(MultipartFile file)
    {
        if (file.getSize() > MAX_SIZE)
        {
            throw new IllegalArgumentException(
                "Each photo must be smaller than 5 MB");
        }

        try (ImageInputStream input =
                 ImageIO.createImageInputStream(file.getInputStream()))
        {
            if (input == null)
            {
                throw new IllegalArgumentException("Invalid image");
            }

            Iterator<ImageReader> readers =
                ImageIO.getImageReaders(input);

            if (!readers.hasNext())
            {
                throw new IllegalArgumentException(
                    "Invalid or unsupported image");
            }

            ImageReader reader = readers.next();

            try
            {
                reader.setInput(input, true, true);

                String format = reader.getFormatName();

                if (!format.equalsIgnoreCase("JPEG")
                    && !format.equalsIgnoreCase("PNG"))
                {
                    throw new IllegalArgumentException(
                        "Only JPEG and PNG photos are allowed");
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width > MAX_DIMENSION
                    || height > MAX_DIMENSION)
                {
                    throw new IllegalArgumentException(
                        "Image dimensions exceed the allowed limit");
                }

                BufferedImage original = reader.read(0);

                boolean isPng = format.equalsIgnoreCase("PNG");

                BufferedImage cleanImage = new BufferedImage(
                    width,
                    height,
                    isPng ? BufferedImage.TYPE_INT_ARGB
                          : BufferedImage.TYPE_INT_RGB
                );

                Graphics2D graphics = cleanImage.createGraphics();

                try
                {
                    graphics.drawImage(original, 0, 0, null);
                }
                finally
                {
                    graphics.dispose();
                }

                ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

                boolean written = ImageIO.write(
                    cleanImage,
                    isPng ? "png" : "jpeg",
                    output
                );

                if (!written)
                {
                    throw new IllegalArgumentException(
                        "Unable to process image");
                }

                if (output.size() > MAX_SIZE)
                {
                    throw new IllegalArgumentException(
                        "Processed image exceeds 5 MB");
                }

                return new Photo(
                    null,
                    null,
                    output.toByteArray(),
                    isPng ? "image/png" : "image/jpeg"
                );
            }
            finally
            {
                reader.dispose();
            }
        }
        catch (IOException e)
        {
            throw new IllegalArgumentException(
                "Unable to process the uploaded photo");
        }
    }

    public void savePhotos(Long complaintId, List<Photo> photos)
    {
        for (Photo photo : photos)
        {
            Photo linkedPhoto = new Photo(
                null,
                complaintId,
                photo.getImageData(),
                photo.getContentType()
            );

            photoRepository.save(linkedPhoto);
        }
    }

    public List<Long> getPhotoIds(Long complaintId)
    {
        return photoRepository.findIdsByComplaintId(complaintId);
    }

    public Photo getPhoto(Long id)
    {
        return photoRepository.findById(id);
    }
}
