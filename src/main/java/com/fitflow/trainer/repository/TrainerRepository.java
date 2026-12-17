package com.fitflow.trainer.repository;

import com.fitflow.trainer.entity.Trainer;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    boolean existsByUser_Id(Long userId);

    boolean existsByUser_IdAndIdNot(Long userId, Long id);

    Optional<Trainer> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select t from Trainer t
            where (:search is null
                or lower(t.name) like lower(concat('%', :search, '%'))
                or lower(t.specialization) like lower(concat('%', :search, '%')))
                and (:active is null or t.isActive = :active)
            """)
    Page<Trainer> search(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
