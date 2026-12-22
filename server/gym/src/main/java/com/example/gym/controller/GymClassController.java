package com.example.gym.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.example.gym.dto.GymClassRequest;
import com.example.gym.dto.GymClassResponse;
import com.example.gym.dto.RegistrationResponse;
import com.example.gym.service.GymClassService;
import com.example.gym.service.RegistrationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class GymClassController {

    private final GymClassService gymClassService;
    private final RegistrationService registrationService;

    @GetMapping
    public ResponseEntity<List<GymClassResponse>> getAll(@RequestParam(required = false) String title) {
        return ResponseEntity.ok(gymClassService.getAllClasses(title));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GymClassResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(gymClassService.getClassById(id));
    }

    @PostMapping
    public ResponseEntity<GymClassResponse> create(@Valid @RequestBody GymClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gymClassService.createClass(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GymClassResponse> update(@PathVariable Long id, @Valid @RequestBody GymClassRequest request) {
        return ResponseEntity.ok(gymClassService.updateClass(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gymClassService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/registrations")
    public ResponseEntity<List<RegistrationResponse>> getRoster(@PathVariable Long id) {
        return ResponseEntity.ok(registrationService.getClassRoster(id));
    }
}