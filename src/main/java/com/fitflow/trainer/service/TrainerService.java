package com.fitflow.trainer.service;

import com.fitflow.exception.BadRequestException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.trainer.dto.TrainerRequest;
import com.fitflow.trainer.dto.TrainerResponse;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.mapper.TrainerMapper;
import com.fitflow.trainer.repository.TrainerRepository;
import com.fitflow.user.entity.User;
import com.fitflow.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final TrainerMapper trainerMapper;

    public TrainerResponse createTrainer(TrainerRequest request) {
        if (trainerRepository.existsByUser_Id(request.getUserId())) {
            throw new BadRequestException("A trainer profile already exists for this user");
        }
        validatePhone(request.getPhone(), null);

        User user = findUserById(request.getUserId());
        Trainer trainer = trainerMapper.toEntity(request, user);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    @Transactional(readOnly = true)
    public List<TrainerResponse> getAllTrainers() {
        return trainerRepository.findAll().stream()
                .map(trainerMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TrainerResponse getTrainerById(Long id) {
        return trainerMapper.toResponse(findTrainerById(id));
    }

    public TrainerResponse updateTrainer(Long id, TrainerRequest request) {
        Trainer trainer = findTrainerById(id);
        if (trainerRepository.existsByUser_IdAndIdNot(request.getUserId(), id)) {
            throw new BadRequestException("A trainer profile already exists for this user");
        }
        validatePhone(request.getPhone(), id);

        User user = findUserById(request.getUserId());
        trainer.setUser(user);
        trainer.setName(user.getFullName());
        trainerMapper.updateEntity(request, trainer);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    public TrainerResponse deleteTrainer(Long id) {
        Trainer trainer = findTrainerById(id);
        trainer.setActive(false);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    private Trainer findTrainerById(Long id) {
        return trainerRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private void validatePhone(String phone, Long trainerId) {
        if (phone == null || phone.isBlank()) {
            return;
        }

        boolean alreadyUsed = trainerId == null
                ? trainerRepository.existsByPhone(phone)
                : trainerRepository.existsByPhoneAndIdNot(phone, trainerId);
        if (alreadyUsed) {
            throw new BadRequestException("A trainer with this phone number already exists");
        }
    }
}
