package com.projectpulse.ProjectPulse.repository;

import com.projectpulse.ProjectPulse.model.Commit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import java.util.List;

public interface CommitRepository extends JpaRepository<Commit, Long> {

    List<Commit> findByOwnerAndRepositoryName(
            String owner, String repositoryName
    );

    List<Commit> findByOwnerAndRepositoryNameAndAuthor(
        String owner,
        String repositoryName,
        String author
);

    List<Commit> findByOwnerAndRepositoryNameAndCommitDateBetween(
        String owner,
        String repositoryName,
        LocalDateTime startDate,
        LocalDateTime endDate
);
}