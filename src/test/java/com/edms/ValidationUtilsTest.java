package com.edms;

import com.edms.utils.ValidationUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilsTest {

    @Test
    void emailValidation() {
        assertTrue(ValidationUtils.isValidEmail("admin@168winwin.vn"));
        assertFalse(ValidationUtils.isValidEmail("sai-dinh-dang"));
        assertFalse(ValidationUtils.isValidEmail(""));
    }

    @Test
    void fileExtensionAndSizeValidation() {
        assertTrue(ValidationUtils.isAllowedExtension("hop_dong.pdf"));
        assertTrue(ValidationUtils.isAllowedExtension("baocao.XLSX"));
        assertFalse(ValidationUtils.isAllowedExtension("virus.exe"));
        assertFalse(ValidationUtils.isAllowedExtension("khongcoduoi"));
        assertTrue(ValidationUtils.isAllowedFileSize(1024));
        assertFalse(ValidationUtils.isAllowedFileSize(0));
        assertFalse(ValidationUtils.isAllowedFileSize(ValidationUtils.MAX_FILE_SIZE_BYTES + 1));
    }
}
