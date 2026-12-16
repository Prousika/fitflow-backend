package com.fitflow.workout.mapper;

import com.fitflow.trainer.entity.Trainer;
import com.fitflow.workout.dto.WorkoutTemplateRequest;
import com.fitflow.workout.dto.WorkoutTemplateResponse;
import com.fitflow.workout.dto.WorkoutTemplateSummaryResponse;
import com.fitflow.workout.entity.WorkoutTemplate;
import org.springframework.stereotype.Component;

@Component
public class WorkoutTemplateMapper {

    public WorkoutTemplate toEntity(WorkoutTemplateRequest request, Trainer trainer) {
        WorkoutTemplate template = new WorkoutTemplate();
        updateEntity(request, template, trainer);
        return template;
    }

    public void updateEntity(WorkoutTemplateRequest request, WorkoutTemplate template, Trainer trainer) {
        template.setTrainer(trainer);
        template.setName(request.getName().trim());
        template.setDescription(request.getDescription());
        template.setLevel(request.getLevel());
    }

    public WorkoutTemplateResponse toResponse(WorkoutTemplate template) {
        return new WorkoutTemplateResponse(
                template.getId(),
                template.getTrainer().getId(),
                template.getName(),
                template.getDescription(),
                template.getLevel(),
                template.getIsActive()
        );
    }

    public WorkoutTemplateSummaryResponse toSummaryResponse(WorkoutTemplate template) {
        return new WorkoutTemplateSummaryResponse(
                template.getId(),
                template.getTrainer().getId(),
                template.getName(),
                template.getLevel()
        );
    }
}
