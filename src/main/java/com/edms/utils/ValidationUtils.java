package com.edms.utils;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Tiện ích kiểm tra dữ liệu đầu vào thống nhất cho toàn nhóm.
 */
public final class ValidationUtils {

    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB
    public static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "jpg", "jpeg", "png"
    );

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-\\s]{8,15}$");

    private ValidationUtils() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return true;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static String getExtension(String fileName) {
        if (isBlank(fileName)) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static boolean isAllowedExtension(String fileName) {
        return ALLOWED_EXTENSIONS.contains(getExtension(fileName));
    }

    public static boolean isAllowedFileSize(long bytes) {
        return bytes > 0 && bytes <= MAX_FILE_SIZE_BYTES;
    }

    public static String sanitizeFileName(String fileName) {
        if (isBlank(fileName)) {
            return "file";
        }
        String nameOnly = fileName.replace('\\', '/');
        int slash = nameOnly.lastIndexOf('/');
        if (slash >= 0) {
            nameOnly = nameOnly.substring(slash + 1);
        }
        return nameOnly.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
