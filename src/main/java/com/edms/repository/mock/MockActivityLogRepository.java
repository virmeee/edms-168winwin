package com.edms.repository.mock;

import com.edms.model.ActivityLog;
import com.edms.repository.ActivityLogRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MockActivityLogRepository implements ActivityLogRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private ActivityLog enrich(ActivityLog l) {
        l.setUserName(db.getUserFullName(l.getUserId()));
        return l;
    }

    @Override
    public List<ActivityLog> findAll() {
        return db.logs.stream()
                .map(this::enrich)
                .sorted(Comparator.comparing(ActivityLog::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<ActivityLog> search(String action, String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return findAll().stream().filter(l -> {
            if (action != null && !action.isBlank() && !"Tất cả".equalsIgnoreCase(action)
                    && !l.getAction().equalsIgnoreCase(action)) {
                return false;
            }
            if (!kw.isEmpty()) {
                return (l.getDetails() != null && l.getDetails().toLowerCase(Locale.ROOT).contains(kw))
                        || (l.getUserName() != null && l.getUserName().toLowerCase(Locale.ROOT).contains(kw))
                        || (l.getObjectType() != null && l.getObjectType().toLowerCase(Locale.ROOT).contains(kw));
            }
            return true;
        }).toList();
    }

    @Override
    public ActivityLog save(ActivityLog log) {
        log.setLogId(db.logSeq.getAndIncrement());
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(LocalDateTime.now());
        }
        db.logs.add(log);
        return enrich(log);
    }
}
