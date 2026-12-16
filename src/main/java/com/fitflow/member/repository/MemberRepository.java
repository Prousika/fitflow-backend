package com.fitflow.member.repository;

import com.fitflow.member.entity.Member;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByUser_Id(Long userId);

    boolean existsByUser_IdAndIdNot(Long userId, Long id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    Optional<Member> findByUser_IdAndIsActiveTrue(Long userId);

    List<Member> findAllByTrainer_IdAndIsActiveTrue(Long trainerId);

    List<Member> findAllByIsActiveTrue();

    Optional<Member> findByIdAndIsActiveTrue(Long id);
}
