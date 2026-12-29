package com.pfa.sirh.repository;

import com.pfa.sirh.entity.Notification;
import com.pfa.sirh.entity.enums.TypeNotif;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEmployeId(Long employeId);
    List<Notification> findByEmployeIdAndLu(Long employeId, Boolean lu);
    List<Notification> findByType(TypeNotif type);
    long countByEmployeIdAndLu(Long employeId, Boolean lu);
}