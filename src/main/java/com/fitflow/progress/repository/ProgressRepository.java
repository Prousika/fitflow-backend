package com.fitflow.progress.repository;

import com.fitflow.progress.entity.ProgressLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressRepository extends JpaRepository<ProgressLog, Long> {

    List<ProgressLog> findByMember_IdOrderByRecordedDateDescIdDesc(Long memberId);
}
