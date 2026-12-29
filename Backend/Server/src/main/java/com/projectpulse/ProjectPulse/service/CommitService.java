
package com.projectpulse.ProjectPulse.service;

import tools.jackson.databind.JsonNode;

import com.projectpulse.ProjectPulse.model.Commit;
import com.projectpulse.ProjectPulse.repository.CommitRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CommitService {

    private final CommitRepository commitRepository;
    private final RestClient restClient;

    private static final int PAGE_SIZE = 100;

    public CommitService(CommitRepository commitRepository) {
        this.commitRepository = commitRepository;

        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github+json")
                .build();
    }

    // Filter commits by author
    public List<Commit> filterCommitsByAuthor(
            String owner, String name, String author) {

        return commitRepository
                .findByOwnerAndRepositoryNameAndAuthor(
                        owner, name, author);
    }

    // Filter commits by date
    public List<Commit> filterCommitsByDate(
            String owner,
            String name,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return commitRepository
                .findByOwnerAndRepositoryNameAndCommitDateBetween(
                        owner, name, startDate, endDate);
    }

    // Fetch contributors directly from GitHub
    public Map<String, Long> getContributorStats(
            String owner, String name) {

        try {
            Map<String, Long> contributors = new LinkedHashMap<>();

            int page = 1;

            while (true) {

                JsonNode response = restClient.get()
                        .uri(
                                "/repos/{owner}/{name}/contributors?per_page={size}&page={page}&anon=1",
                                owner, name, PAGE_SIZE, page
                        )
                        .retrieve()
                        .body(JsonNode.class);

                if (response == null || !response.isArray()
                        || response.isEmpty()) {
                    break;
                }

                for (JsonNode item : response) {

                    String contributor =
                            item.path("login").asText("");

                    if (contributor.isBlank()) {
                        contributor = item.path("name")
                                .asText("Anonymous contributor");
                    }

                    long contributions =
                            item.path("contributions").asLong(0);

                    contributors.merge(
                            contributor,
                            contributions,
                            Long::sum
                    );
                }

                if (response.size() < PAGE_SIZE) {
                    break;
                }

                page++;
            }

            return contributors;

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "GitHub repository not found"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to fetch GitHub contributors"
            );
        }
    }

    // Fetch all available commits using pagination
    public List<Commit> fetchCommits(String owner, String name) {

        try {
            List<Commit> commits = new ArrayList<>();
            Set<String> seenShas = new HashSet<>();

            int page = 1;

            while (true) {

                JsonNode response = restClient.get()
                        .uri(
                                "/repos/{owner}/{name}/commits?per_page={size}&page={page}",
                                owner, name, PAGE_SIZE, page
                        )
                        .retrieve()
                        .body(JsonNode.class);

                if (response == null || !response.isArray()
                        || response.isEmpty()) {
                    break;
                }

                for (JsonNode item : response) {

                    String sha = item.path("sha").asText("");

                    if (sha.isBlank() || !seenShas.add(sha)) {
                        continue;
                    }

                    Commit commit = new Commit();

                    commit.setOwner(owner);
                    commit.setRepositoryName(name);
                    commit.setCommitSha(sha);

                    commit.setAuthor(
                            item.path("commit")
                                    .path("author")
                                    .path("name")
                                    .asText("Unknown")
                    );

                    commit.setMessage(
                            item.path("commit")
                                    .path("message")
                                    .asText("")
                    );

                    String date = item.path("commit")
                            .path("author")
                            .path("date")
                            .asText("");

                    if (!date.isBlank()) {
                        commit.setCommitDate(
                                OffsetDateTime.parse(date)
                                        .toLocalDateTime()
                        );
                    }

                    commits.add(commit);
                }

                if (response.size() < PAGE_SIZE) {
                    break;
                }

                page++;
            }

            return commitRepository.saveAll(commits);

        } catch (RestClientResponseException e) {

            if (e.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "GitHub repository not found"
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "GitHub API request failed"
            );
        }
    }

    // Calculate repository activity
    public Map<String, Object> getRepositoryActivity(
            String owner, String name) {

        List<Commit> commits =
                commitRepository.findByOwnerAndRepositoryName(owner, name);

        Map<String, Object> activity = new HashMap<>();

        long totalCommits = commits.stream()
                .map(Commit::getCommitSha)
                .filter(sha -> sha != null && !sha.isBlank())
                .distinct()
                .count();

        Map<String, Long> contributorStats =
                getContributorStats(owner, name);

        long totalContributors = contributorStats.size();

        String mostActiveContributor = contributorStats.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No contributors");

        String latestCommitDate = commits.stream()
                .map(Commit::getCommitDate)
                .filter(date -> date != null)
                .max(LocalDateTime::compareTo)
                .map(Object::toString)
                .orElse("No commits");

        activity.put("totalCommits", totalCommits);
        activity.put("totalContributors", totalContributors);
        activity.put("mostActiveContributor", mostActiveContributor);
        activity.put("latestCommitDate", latestCommitDate);

        return activity;
    }
}
