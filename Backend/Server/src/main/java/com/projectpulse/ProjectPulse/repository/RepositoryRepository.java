package com.projectpulse.ProjectPulse.repository;

import com.projectpulse.ProjectPulse.model.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositoryRepository
        extends JpaRepository<Repository, Long> {

    Optional<Repository> findByOwnerAndName(
        String owner, String name
    );
}