package com.edms.service;

import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.repository.CategoryRepository;
import com.edms.repository.DocumentRepository;
import com.edms.repository.UserRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Phụ trách: Thành viên 6 (TV6) - Thống kê Dashboard và Báo cáo.
 */
public class ReportService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ReportService(DocumentRepository documentRepository,
                         UserRepository userRepository,
                         CategoryRepository categoryRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public SummaryStats getSummary() {
        List<Document> docs = documentRepository.findAll();
        long pending = docs.stream().filter(d -> d.getStatus() == DocumentStatus.PENDING).count();
        long approved = docs.stream().filter(d -> d.getStatus() == DocumentStatus.APPROVED).count();
        long rejected = docs.stream().filter(d -> d.getStatus() == DocumentStatus.REJECTED).count();
        return new SummaryStats(
                docs.size(),
                userRepository.findAll().size(),
                categoryRepository.findAll().size(),
                pending,
                approved,
                rejected
        );
    }

    public Map<String, Long> countByCategory(LocalDate from, LocalDate to) {
        return filterByDate(from, to).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getCategoryName() == null ? "Chưa phân loại" : d.getCategoryName(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> countByDepartment(LocalDate from, LocalDate to) {
        return filterByDate(from, to).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getDepartmentName() == null ? "Chưa gán" : d.getDepartmentName(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> countByStatus(LocalDate from, LocalDate to) {
        return filterByDate(from, to).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getStatus().getDisplayName(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> countByCreator(LocalDate from, LocalDate to) {
        return filterByDate(from, to).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getCreatedByName() == null ? "—" : d.getCreatedByName(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    private List<Document> filterByDate(LocalDate from, LocalDate to) {
        return documentRepository.findAll().stream().filter(d -> {
            if (d.getCreatedAt() == null) {
                return true;
            }
            LocalDate date = d.getCreatedAt().toLocalDate();
            if (from != null && date.isBefore(from)) {
                return false;
            }
            if (to != null && date.isAfter(to)) {
                return false;
            }
            return true;
        }).toList();
    }

    public record SummaryStats(
            long totalDocuments,
            long totalUsers,
            long totalCategories,
            long pendingDocuments,
            long approvedDocuments,
            long rejectedDocuments
    ) {
    }
}
