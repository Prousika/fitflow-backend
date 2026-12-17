package com.fitflow.trainer.service;

import com.fitflow.common.dto.PaginationResponse;
import com.fitflow.common.pagination.PaginationSupport;
import com.fitflow.exception.DuplicateResourceException;
import com.fitflow.exception.ResourceNotFoundException;
import com.fitflow.trainer.dto.TrainerRequest;
import com.fitflow.trainer.dto.TrainerResponse;
import com.fitflow.trainer.entity.Trainer;
import com.fitflow.trainer.mapper.TrainerMapper;
import com.fitflow.trainer.repository.TrainerRepository;
import com.fitflow.user.entity.User;
import com.fitflow.user.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
            throw new DuplicateResourceException("A trainer profile already exists for this user");
        }

        User user = findUserById(request.getUserId());
        Trainer trainer = trainerMapper.toEntity(request, user);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    @Transactional(readOnly = true)
    public PaginationResponse<TrainerResponse> getAllTrainers(
            int page, int size, String sortBy, String direction, String search, Boolean active
    ) {
        Page<Trainer> trainers = trainerRepository.search(
                PaginationSupport.normalizeSearch(search),
                active,
                PaginationSupport.pageable(
                        page, size, sortBy, direction,
                        Set.of("id", "name", "specialization", "qualification", "experienceYears",
                                "phone", "salary", "isActive", "createdAt", "updatedAt"))
        );
        return PaginationResponse.from(trainers.map(trainerMapper::toResponse), sortBy, direction);
    }

    @Transactional(readOnly = true)
    public TrainerResponse getTrainerById(Long id) {
        return trainerMapper.toResponse(findTrainerById(id));
    }

    public TrainerResponse updateTrainer(Long id, TrainerRequest request) {
        Trainer trainer = findTrainerById(id);
        if (trainerRepository.existsByUser_IdAndIdNot(request.getUserId(), id)) {
            throw new DuplicateResourceException("A trainer profile already exists for this user");
        }

        User user = findUserById(request.getUserId());
        trainer.setUser(user);
        trainerMapper.updateEntity(request, trainer);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    public TrainerResponse deleteTrainer(Long id) {
        Trainer trainer = findTrainerById(id);
        trainer.setIsActive(false);
        return trainerMapper.toResponse(trainerRepository.save(trainer));
    }

    private Trainer findTrainerById(Long id) {
        return trainerRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

}
