package com.fitflow.trainer.repository;

import com.fitflow.trainer.entity.Trainer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    boolean existsByUser_Id(Long userId);

    boolean existsByUser_IdAndIdNot(Long userId, Long id);

    Optional<Trainer> findByIdAndIsActiveTrue(Long id);
}
