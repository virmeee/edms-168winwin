package com.edms;

import com.edms.model.RoleType;
import com.edms.service.ServiceFactory;
import com.edms.view.LoginFrame;
import com.edms.view.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UiSmokeTest {

    @Test
    void mockServicesAndFramesInitializeCleanly() throws Exception {
        ServiceFactory.resetForTest();
        ServiceFactory sf = ServiceFactory.getInstance();
        assertTrue(sf.documentService.findAll().size() >= 10);
        assertEquals(4, sf.userService.findAllRoles().size());

        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        SwingUtilities.invokeAndWait(() -> {
            FlatLightLaf.setup();
            LoginFrame login = new LoginFrame();
            login.dispose();

            sf.authService.quickLogin(RoleType.ADMIN);
            MainFrame main = new MainFrame();
            main.switchPanel("DASHBOARD");
            main.switchPanel("DOCUMENT");
            main.switchPanel("SEARCH_SHARE");
            main.switchPanel("APPROVAL");
            main.switchPanel("CATEGORY");
            main.switchPanel("USER_DEPT");
            main.switchPanel("PERMISSION");
            main.switchPanel("LOG");
            main.switchPanel("REPORT");
            main.dispose();
        });
    }
}
