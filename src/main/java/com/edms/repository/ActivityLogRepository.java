package com.edms.repository;

import com.edms.model.ActivityLog;
import java.util.List;

/**
 * Phụ trách: Thành viên 5 (TV5)
 */
public interface ActivityLogRepository {
    List<ActivityLog> findAll();
    List<ActivityLog> search(String action, String keyword);
    ActivityLog save(ActivityLog log);
}
