package com.fitflow.progress.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.member.entity.Member;
import com.fitflow.member.repository.MemberRepository;
import com.fitflow.progress.dto.ProgressRequest;
import com.fitflow.progress.dto.ProgressResponse;
import com.fitflow.progress.entity.ProgressLog;
import com.fitflow.progress.mapper.ProgressMapper;
import com.fitflow.progress.repository.ProgressRepository;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.repository.TrainerRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final ProgressMapper progressMapper;

    public ProgressResponse createProgress(ProgressRequest request) {
        Member member = findMemberById(request.getMemberId());
        Trainer trainer = findTrainerById(request.getTrainerId());
        ProgressLog progress = progressMapper.toEntity(request, member, trainer);
        return progressMapper.toResponse(progressRepository.save(progress));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<ProgressResponse> getAllProgress(
            int page, int size, String sortBy, String direction, Long memberId
    ) {
        Pageable pageable = PaginationSupport.pageable(
                page, size, sortBy, direction,
                Set.of("id", "weightKg", "bodyFatPercent", "muscleMassKg", "recordedDate"));
        Page<ProgressLog> records = memberId == null
                ? progressRepository.findAll(pageable)
                : progressRepository.findByMember_Id(memberId, pageable);
        return PaginationResponse.from(records.map(progressMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public ProgressResponse getProgressById(Long id) {
        return progressMapper.toResponse(findProgressById(id));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<ProgressResponse> getProgressHistoryByMember(
            Long memberId, int page, int size, String sortBy, String direction
    ) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        Page<ProgressLog> records = progressRepository.findByMember_Id(
                memberId,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "weightKg", "bodyFatPercent", "muscleMassKg", "recordedDate"))
        );
        return PaginationResponse.from(records.map(progressMapper::toResponse), sortBy, direction);
    }

    public ProgressResponse updateProgress(Long id, ProgressRequest request) {
        ProgressLog progress = findProgressById(id);
        Member member = findMemberById(request.getMemberId());
        Trainer trainer = findTrainerById(request.getTrainerId());
        progressMapper.updateEntity(request, progress, member, trainer);
        return progressMapper.toResponse(progressRepository.save(progress));
    }

    public ProgressResponse deleteProgress(Long id) {
        ProgressLog progress = findProgressById(id);
        ProgressResponse response = progressMapper.toResponse(progress);
        progressRepository.delete(progress);
        return response;
    }

    private ProgressLog findProgressById(Long id) {
        return progressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Progress record not found with id: " + id));
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }

    private Trainer findTrainerById(Long id) {
        if (id == null) {
            return null;
        }
        return trainerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + id));
    }
}
