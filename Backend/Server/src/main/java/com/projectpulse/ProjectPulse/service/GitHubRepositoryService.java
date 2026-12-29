package com.projectpulse.ProjectPulse.service;

import tools.jackson.databind.JsonNode;
import com.projectpulse.ProjectPulse.model.Repository;
import com.projectpulse.ProjectPulse.repository.RepositoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class GitHubRepositoryService {

    private final RepositoryRepository repositoryRepository;
    private final RestClient restClient;

    public GitHubRepositoryService(
        RepositoryRepository repositoryRepository) {

    this.repositoryRepository = repositoryRepository;

    this.restClient = RestClient.builder()
            .baseUrl("https://api.github.com")
            .defaultHeader("Accept", "application/vnd.github+json")
            .build();
}

    public Repository fetchRepository(String owner, String name) {

        try {
            JsonNode response = restClient.get()
                    .uri("/repos/{owner}/{name}", owner, name)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Empty response from GitHub"
                );
            }

            Repository repo = repositoryRepository
                    .findByOwnerAndName(owner, name)
                    .orElse(new Repository());

            repo.setOwner(response.path("owner")
                    .path("login").asText(owner));

            repo.setName(response.path("name").asText(name));

            repo.setDescription(
                    response.path("description").isNull()
                    ? null
                    : response.path("description").asText()
            );

            repo.setStars(
                    response.path("stargazers_count").asInt()
            );

            repo.setForks(
                    response.path("forks_count").asInt()
            );

            repo.setOpenIssues(
                    response.path("open_issues_count").asInt()
            );

            repo.setDefaultBranch(
                    response.path("default_branch").asText()
            );

            repo.setHtmlUrl(
                    response.path("html_url").asText()
            );

            return repositoryRepository.save(repo);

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

    public Repository getSavedRepository(
            String owner, String name) {

        return repositoryRepository
                .findByOwnerAndName(owner, name)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Repository not found in ProjectPulse database"
                ));
    }
}