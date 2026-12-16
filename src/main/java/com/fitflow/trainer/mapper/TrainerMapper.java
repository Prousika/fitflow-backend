package com.fitflow.trainer.mapper;

import com.fitflow.trainer.dto.TrainerRequest;
import com.fitflow.trainer.dto.TrainerResponse;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TrainerMapper {

    public Trainer toEntity(TrainerRequest request, User user) {
        Trainer trainer = new Trainer();
        trainer.setUser(user);
        updateEntity(request, trainer);
        return trainer;
    }

    public void updateEntity(TrainerRequest request, Trainer trainer) {
        trainer.setName(request.getName());
        trainer.setSpecialization(request.getSpecialization());
        trainer.setQualification(request.getQualification());
        trainer.setExperienceYears(request.getExperienceYears());
        trainer.setPhone(request.getPhone());
        trainer.setSalary(request.getSalary());
        if (request.getIsActive() != null) {
            trainer.setIsActive(request.getIsActive());
        }
    }

    public TrainerResponse toResponse(Trainer trainer) {
        return new TrainerResponse(
                trainer.getId(),
                trainer.getUser().getId(),
                trainer.getName(),
                trainer.getSpecialization(),
                trainer.getQualification(),
                trainer.getExperienceYears(),
                trainer.getPhone(),
                trainer.getSalary(),
                trainer.getIsActive()
        );
    }
}
