package com.fitflow.member.repository;

import com.fitflow.member.entity.Member;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByUser_Id(Long userId);

    boolean existsByUser_IdAndIdNot(Long userId, Long id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    Optional<Member> findByUser_IdAndIsActiveTrue(Long userId);

    List<Member> findAllByTrainer_IdAndIsActiveTrue(Long trainerId);

    List<Member> findAllByIsActiveTrue();

    Optional<Member> findByIdAndIsActiveTrue(Long id);

    @Query("""
            select m from Member m
            left join m.trainer trainer
            where m.isActive = true
                and (:trainerId is null or trainer.id = :trainerId)
                and (:search is null
                    or lower(m.name) like lower(concat('%', :search, '%'))
                    or lower(m.phone) like lower(concat('%', :search, '%')))
            """)
    Page<Member> searchActive(
            @Param("search") String search,
            @Param("trainerId") Long trainerId,
            Pageable pageable
    );
}
