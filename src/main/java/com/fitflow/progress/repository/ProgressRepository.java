package com.fitflow.progress.repository;

import com.fitflow.progress.entity.ProgressLog;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressRepository extends JpaRepository<ProgressLog, Long> {

    List<ProgressLog> findByMember_IdOrderByRecordedDateDescIdDesc(Long memberId);

    Page<ProgressLog> findByMember_Id(Long memberId, Pageable pageable);
}
