package lorenzomariapiscolla.filmdex.tools;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lorenzomariapiscolla.filmdex.exceptions.BadRequestException;
import lorenzomariapiscolla.filmdex.exceptions.ExternalApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Component
public class CloudinaryUploader {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final Cloudinary cloudinary;

    public CloudinaryUploader(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public String uploadAvatar(MultipartFile file) {
        return uploadAndTransform(file, "c_fill,g_face,h_300,w_300");
    }

    public String uploadCollectionCover(MultipartFile file) {
        return uploadAndTransform(file, "c_fill,h_600,w_1200");
    }

    private String uploadAndTransform(MultipartFile file, String transformation) {
        // Validazione prima del try-catch così un file non valido risponde 400 e non 502
        validateFile(file);

        Map<?, ?> uploadResult;
        try {
            uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
        } catch (IOException | RuntimeException ex) {
            throw new ExternalApiException("Errore durante il caricamento dell'immagine su Cloudinary");
        }

        Object secureUrlObj = uploadResult.get("secure_url");
        if (secureUrlObj == null) {
            throw new ExternalApiException("Cloudinary non ha restituito un URL valido");
        }
        String secureUrl = secureUrlObj.toString();
        return secureUrl.replace("/upload/", "/upload/" + transformation + "/");
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Il file immagine è obbligatorio");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Il file supera la dimensione massima consentita di 5 MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Formato immagine non supportato: usa JPEG, PNG o WEBP");
        }
    }
}
