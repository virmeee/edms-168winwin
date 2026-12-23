package com.edms.utils;

import com.edms.config.AppConfig;
import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.UUID;

/**
 * Xử lý tệp an toàn: sao chép vào storage/documents, chống path traversal, tính SHA-256.
 */
public final class FileUtils {

    private FileUtils() {
    }

    public static Path getStorageRoot() {
        Path root = Path.of(AppConfig.getStorageDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ignored) {
        }
        return root;
    }

    public static Path resolveSafe(String relativeOrStoredPath) {
        if (ValidationUtils.isBlank(relativeOrStoredPath)) {
            throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ");
        }
        Path root = getStorageRoot();
        Path candidate = Path.of(relativeOrStoredPath);
        if (!candidate.isAbsolute()) {
            String normalized = relativeOrStoredPath.replace('\\', '/');
            String storageDir = AppConfig.getStorageDir().replace('\\', '/');
            if (normalized.startsWith(storageDir + "/")) {
                normalized = normalized.substring(storageDir.length() + 1);
            }
            candidate = root.resolve(normalized);
        }
        Path resolved = candidate.toAbsolutePath().normalize();
        if (!resolved.startsWith(root)) {
            throw new SecurityException("Phát hiện đường dẫn truy cập ngoài thư mục lưu trữ!");
        }
        return resolved;
    }

    public static StoredFileInfo storeFile(Path sourceFile, int versionNumber) throws IOException {
        if (sourceFile == null || !Files.exists(sourceFile)) {
            throw new IOException("Không tìm thấy tệp nguồn");
        }
        String originalName = sourceFile.getFileName().toString();
        if (!ValidationUtils.isAllowedExtension(originalName)) {
            throw new IllegalArgumentException("Định dạng tệp không được hỗ trợ. Chỉ chấp nhận: "
                    + String.join(", ", ValidationUtils.ALLOWED_EXTENSIONS));
        }
        long size = Files.size(sourceFile);
        if (!ValidationUtils.isAllowedFileSize(size)) {
            throw new IllegalArgumentException("Dung lượng tệp vượt quá giới hạn 10 MB hoặc tệp rỗng.");
        }

        String ext = ValidationUtils.getExtension(originalName);
        String safeFileName = "v" + versionNumber + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        Path dest = resolveSafe(safeFileName);
        Files.copy(sourceFile, dest, StandardCopyOption.REPLACE_EXISTING);

        String hash = computeSha256(dest);
        String relativePath = AppConfig.getStorageDir().replace('\\', '/') + "/" + safeFileName;
        return new StoredFileInfo(
                ValidationUtils.sanitizeFileName(originalName),
                relativePath,
                ext.toUpperCase(Locale.ROOT),
                size,
                hash
        );
    }

    public static String computeSha256(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    md.update(buffer, 0, read);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thiếu thuật toán SHA-256", e);
        }
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.US, "%.1f KB", kb);
        }
        return String.format(Locale.US, "%.2f MB", kb / 1024.0);
    }

    public static void downloadFile(String storedPath, Path destination) throws IOException {
        Path source = resolveSafe(storedPath);
        if (!Files.exists(source)) {
            // Dữ liệu mock không có tệp vật lý -> tạo tệp mẫu để người dùng thử nghiệm mượt
            String sample = "Tệp mẫu từ chế độ MOCK - EDMS 168winwin\nĐường dẫn logic: " + storedPath + "\n";
            Files.writeString(destination, sample);
            return;
        }
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void openFile(String storedPath) throws IOException {
        Path source = resolveSafe(storedPath);
        if (!Files.exists(source)) {
            throw new IOException("Tệp mẫu ở chế độ MOCK chưa có bản vật lý trên đĩa.\nHãy dùng chức năng \"Tải lên tài liệu\" để chọn tệp thật!");
        }
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(source.toFile());
        } else {
            throw new IOException("Hệ thống không hỗ trợ mở tệp trực tiếp.");
        }
    }

    public record StoredFileInfo(
            String originalFileName,
            String relativePath,
            String fileType,
            long fileSize,
            String fileHash
    ) {
    }
}
