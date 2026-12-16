package com.fitflow.progress.mapper;

import com.fitflow.member.entity.Member;
import com.fitflow.progress.dto.ProgressRequest;
import com.fitflow.progress.dto.ProgressResponse;
import com.fitflow.progress.entity.ProgressLog;
import com.fitflow.trainer.entity.Trainer;
import org.springframework.stereotype.Component;

@Component
public class ProgressMapper {

    public ProgressLog toEntity(ProgressRequest request, Member member, Trainer trainer) {
        ProgressLog progress = new ProgressLog();
        updateEntity(request, progress, member, trainer);
        return progress;
    }

    public void updateEntity(ProgressRequest request, ProgressLog progress, Member member, Trainer trainer) {
        progress.setMember(member);
        progress.setTrainer(trainer);
        progress.setWeightKg(request.getWeightKg());
        progress.setBodyFatPercent(request.getBodyFatPercent());
        progress.setMuscleMassKg(request.getMuscleMassKg());
        progress.setChestCm(request.getChestCm());
        progress.setWaistCm(request.getWaistCm());
        progress.setArmsCm(request.getArmsCm());
        progress.setPhotoUrl(request.getPhotoUrl());
        progress.setRecordedDate(request.getRecordedDate());
    }

    public ProgressResponse toResponse(ProgressLog progress) {
        return new ProgressResponse(
                progress.getId(),
                progress.getMember().getId(),
                progress.getTrainer() == null ? null : progress.getTrainer().getId(),
                progress.getWeightKg(),
                progress.getBodyFatPercent(),
                progress.getMuscleMassKg(),
                progress.getChestCm(),
                progress.getWaistCm(),
                progress.getArmsCm(),
                progress.getPhotoUrl(),
                progress.getRecordedDate()
        );
    }
}
