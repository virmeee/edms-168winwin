package com.edms.service;

import com.edms.model.ActivityLog;
import com.edms.model.User;
import com.edms.repository.ActivityLogRepository;
import com.edms.utils.SessionManager;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 5 (TV5) - Nhật ký hoạt động (chỉ đọc đối với người dùng).
 */
public class ActivityLogService {

    private final ActivityLogRepository logRepository;

    public ActivityLogService(ActivityLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public void log(String action, String objectType, Integer objectId, String details) {
        ActivityLog log = new ActivityLog();
        User current = SessionManager.getCurrentUser();
        log.setUserId(current == null ? null : current.getUserId());
        log.setAction(action);
        log.setObjectType(objectType);
        log.setObjectId(objectId);
        log.setDetails(details);
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }

    public List<ActivityLog> findAll() {
        return logRepository.findAll();
    }

    public List<ActivityLog> search(String action, String keyword) {
        return logRepository.search(action, keyword);
    }
}
