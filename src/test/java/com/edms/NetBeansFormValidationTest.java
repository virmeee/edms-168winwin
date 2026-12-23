package com.edms;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm tra tự động toàn bộ 20 cặp file NetBeans Matisse (.java + .form):
 * 1. Đủ 20 file .form tương ứng 20 class UI.
 * 2. XML hợp lệ 100%.
 * 3. Chỉ dùng component chuẩn javax.swing.* (mở Design view trên NetBeans không lỗi).
 * 4. Đủ guarded blocks GEN-BEGIN:initComponents / GEN-BEGIN:variables.
 * 5. Mọi name="..." đều được khai báo và mọi handler="..." đều tồn tại trong .java.
 */
class NetBeansFormValidationTest {

    private static final List<String> EXPECTED_FORMS = List.of(
            "src/main/java/com/edms/view/LoginFrame",
            "src/main/java/com/edms/view/MainFrame",
            "src/main/java/com/edms/view/panels/DashboardPanel",
            "src/main/java/com/edms/view/panels/DocumentPanel",
            "src/main/java/com/edms/view/panels/SearchSharePanel",
            "src/main/java/com/edms/view/panels/ApprovalPanel",
            "src/main/java/com/edms/view/panels/CategoryPanel",
            "src/main/java/com/edms/view/panels/UserDepartmentPanel",
            "src/main/java/com/edms/view/panels/PermissionPanel",
            "src/main/java/com/edms/view/panels/ActivityLogPanel",
            "src/main/java/com/edms/view/panels/ReportPanel",
            "src/main/java/com/edms/view/dialogs/ChangePasswordDialog",
            "src/main/java/com/edms/view/dialogs/UserFormDialog",
            "src/main/java/com/edms/view/dialogs/DepartmentFormDialog",
            "src/main/java/com/edms/view/dialogs/CategoryFormDialog",
            "src/main/java/com/edms/view/dialogs/DocumentFormDialog",
            "src/main/java/com/edms/view/dialogs/UploadDocumentDialog",
            "src/main/java/com/edms/view/dialogs/DocumentDetailDialog",
            "src/main/java/com/edms/view/dialogs/ShareDocumentDialog",
            "src/main/java/com/edms/view/dialogs/ApprovalActionDialog"
    );

    @Test
    void allTwentyNetBeansFormsAreValidAndConsistent() throws Exception {
        assertEquals(20, EXPECTED_FORMS.size());
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        for (String base : EXPECTED_FORMS) {
            Path javaPath = Path.of(base + ".java");
            Path formPath = Path.of(base + ".form");

            assertTrue(Files.exists(javaPath), "Thiếu file Java: " + javaPath);
            assertTrue(Files.exists(formPath), "Thiếu file .form: " + formPath);

            String javaSrc = Files.readString(javaPath, StandardCharsets.UTF_8);
            assertTrue(javaSrc.contains("//GEN-BEGIN:initComponents"), base + " thiếu //GEN-BEGIN:initComponents");
            assertTrue(javaSrc.contains("//GEN-END:initComponents"), base + " thiếu //GEN-END:initComponents");
            assertTrue(javaSrc.contains("//GEN-BEGIN:variables"), base + " thiếu //GEN-BEGIN:variables");
            assertTrue(javaSrc.contains("//GEN-END:variables"), base + " thiếu //GEN-END:variables");

            int varsStart = javaSrc.indexOf("//GEN-BEGIN:variables");
            int varsEnd = javaSrc.indexOf("//GEN-END:variables");
            String varsBlock = javaSrc.substring(varsStart, varsEnd);

            Document doc = factory.newDocumentBuilder().parse(formPath.toFile());
            doc.getDocumentElement().normalize();
            assertEquals("Form", doc.getDocumentElement().getTagName(), base + " root tag phải là <Form>");

            checkStandardComponentsAndVariables(base, doc.getElementsByTagName("Component"), varsBlock);
            checkStandardComponentsAndVariables(base, doc.getElementsByTagName("Container"), varsBlock);

            NodeList handlers = doc.getElementsByTagName("EventHandler");
            for (int i = 0; i < handlers.getLength(); i++) {
                Element el = (Element) handlers.item(i);
                String handler = el.getAttribute("handler");
                assertFalse(handler.isBlank(), base + " có EventHandler trống");
                assertTrue(javaSrc.contains("private void " + handler + "("),
                        base + " thiếu method xử lý sự kiện: " + handler);
            }
        }
    }

    private void checkStandardComponentsAndVariables(String base, NodeList nodes, String varsBlock) {
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            String cls = el.getAttribute("class");
            String name = el.getAttribute("name");
            assertTrue(cls.startsWith("javax.swing."),
                    base + " dùng component không chuẩn trong .form: " + cls + " (" + name + ")");
            assertTrue(varsBlock.contains(" " + name + ";"),
                    base + " thiếu khai báo biến trong GEN-BEGIN:variables: " + name);
        }
    }
}
