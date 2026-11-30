package com.example.gym.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gym.dto.GymClassRequest;
import com.example.gym.dto.GymClassResponse;
import com.example.gym.entity.GymClass;
import com.example.gym.entity.RegistrationStatus;
import com.example.gym.entity.Role;
import com.example.gym.entity.User;
import com.example.gym.exception.BadRequestException;
import com.example.gym.exception.ResourceNotFoundException;
import com.example.gym.repository.GymClassRepository;
import com.example.gym.repository.RegistrationRepository;
import com.example.gym.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GymClassService {

    private final GymClassRepository gymClassRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public List<GymClassResponse> getAllClasses(String title) {
        List<GymClass> classes = (title != null && !title.isBlank())
                ? gymClassRepository.findByTitleContainingIgnoreCase(title)
                : gymClassRepository.findAll();
        return classes.stream().map(this::toResponse).toList();
    }

    public GymClassResponse getClassById(Long id) {
        GymClass gymClass = gymClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));
        return toResponse(gymClass);
    }

    public GymClassResponse createClass(GymClassRequest request) {
        User trainer = userRepository.findById(request.trainerId())
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + request.trainerId()));

        if (trainer.getRole() != Role.TRAINER && trainer.getRole() != Role.ADMIN) {
            throw new BadRequestException("Assigned user must have TRAINER role.");
        }

        GymClass gymClass = GymClass.builder()
                .title(request.title())
                .description(request.description())
                .trainer(trainer)
                .startTime(request.startTime())
                .durationMinutes(request.durationMinutes())
                .maxCapacity(request.maxCapacity())
                .build();

        return toResponse(gymClassRepository.save(gymClass));
    }

    public GymClassResponse updateClass(Long id, GymClassRequest request) {
        GymClass gymClass = gymClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));

        User trainer = userRepository.findById(request.trainerId())
                .orElseThrow(() -> new ResourceNotFoundException("Trainer not found with id: " + request.trainerId()));

        gymClass.setTitle(request.title());
        gymClass.setDescription(request.description());
        gymClass.setTrainer(trainer);
        gymClass.setStartTime(request.startTime());
        gymClass.setDurationMinutes(request.durationMinutes());
        gymClass.setMaxCapacity(request.maxCapacity());

        return toResponse(gymClassRepository.save(gymClass));
    }

    public void deleteClass(Long id) {
        if (!gymClassRepository.existsById(id)) {
            throw new ResourceNotFoundException("Class not found with id: " + id);
        }
        gymClassRepository.deleteById(id);
    }

    private GymClassResponse toResponse(GymClass c) {
        long confirmed = registrationRepository.countByGymClassIdAndStatus(c.getId(), RegistrationStatus.CONFIRMED);
        return new GymClassResponse(
                c.getId(), c.getTitle(), c.getDescription(),
                c.getTrainer().getId(), c.getTrainer().getFullName(),
                c.getStartTime(), c.getDurationMinutes(), c.getMaxCapacity(), confirmed
        );
    }
}