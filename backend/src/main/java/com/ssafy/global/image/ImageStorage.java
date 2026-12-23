package com.ssafy.global.image;

import com.ssafy.global.exception.BusinessException;
import com.ssafy.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

/**
 * 업로드한 이미지를 app.upload-dir 폴더에 저장한다.
 * DB에는 '/topics/파일이름' 경로만 넣고, ImageConfig가 /api/images 뒤에 붙여 보여 준다.
 * 저장과 삭제는 DB 트랜잭션 안에서 부른다. 롤백되면 저장한 파일을 지우고, 삭제는 커밋된 뒤에 한다.
 */
@Slf4j
@Component
public class ImageStorage {
    private static final String TOPIC_PATH = "/topics/";

    private final Path root;

    public ImageStorage(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root.resolve("topics"));
    }

    public Path getRoot() {
        return root;
    }

    /** 저장한 경로를 돌려준다. 올린 파일이 없으면 null이다. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            byte[] content = file.getBytes();
            String path = TOPIC_PATH + UUID.randomUUID() + "." + extensionOf(content);
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        deleteFile(path);
                    }
                }
            });
            Files.write(toFile(path), content);
            return path;
        } catch (IOException e) {
            throw new UncheckedIOException("이미지를 저장하지 못했습니다.", e);
        }
    }

    /** 업로드한 이미지만 지운다. 처음부터 들어 있던 /cards 이미지는 그대로 둔다. */
    public void delete(String path) {
        if (path == null || !path.startsWith(TOPIC_PATH)) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteFile(path);
            }
        });
    }

    private Path toFile(String path) {
        return root.resolve(path.substring(1));
    }

    private void deleteFile(String path) {
        try {
            Files.deleteIfExists(toFile(path));
        } catch (IOException e) {
            log.warn("이미지 파일을 지우지 못했습니다: {}", path, e);
        }
    }

    // 파일 이름이나 Content-Type은 속일 수 있으므로 파일의 앞부분으로 형식을 확인한다.
    private static String extensionOf(byte[] content) {
        String head = new String(Arrays.copyOf(content, 12), StandardCharsets.ISO_8859_1);
        if (head.startsWith("\u00FF\u00D8\u00FF")) {
            return "jpg";
        }
        if (head.startsWith("\u0089PNG\r\n")) {
            return "png";
        }
        if (head.startsWith("RIFF") && head.startsWith("WEBP", 8)) {
            return "webp";
        }
        throw new BusinessException(ErrorCode.INVALID_IMAGE);
    }
}
