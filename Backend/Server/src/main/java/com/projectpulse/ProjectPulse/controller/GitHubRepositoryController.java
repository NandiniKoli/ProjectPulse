
package com.projectpulse.ProjectPulse.controller;

import com.projectpulse.ProjectPulse.model.Commit;
import com.projectpulse.ProjectPulse.model.Repository;
import com.projectpulse.ProjectPulse.service.CommitService;
import com.projectpulse.ProjectPulse.service.GitHubRepositoryService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/github")
public class GitHubRepositoryController {

    private final GitHubRepositoryService gitHubService;
    private final CommitService commitService;

    public GitHubRepositoryController(
            GitHubRepositoryService gitHubService,
            CommitService commitService) {

        this.gitHubService = gitHubService;
        this.commitService = commitService;
    }

    @GetMapping("/repos/{owner}/{name}")
    public Repository fetchRepository(
            @PathVariable String owner,
            @PathVariable String name) {

        return gitHubService.fetchRepository(owner, name);
    }

    @GetMapping("/saved/{owner}/{name}")
    public Repository getSavedRepository(
            @PathVariable String owner,
            @PathVariable String name) {

        return gitHubService.getSavedRepository(owner, name);
    }

    @GetMapping("/repos/{owner}/{name}/commits")
    public List<Commit> getCommits(
            @PathVariable String owner,
            @PathVariable String name) {

        return commitService.fetchCommits(owner, name);
    }

    @GetMapping("/repos/{owner}/{name}/contributors")
    public Map<String, Long> getContributors(
            @PathVariable String owner,
            @PathVariable String name) {

        return commitService.getContributorStats(owner, name);
    }

    @GetMapping("/repos/{owner}/{name}/activity")
    public Map<String, Object> getRepositoryActivity(
            @PathVariable String owner,
            @PathVariable String name) {

        return commitService.getRepositoryActivity(owner, name);
    }

    @GetMapping("/repos/{owner}/{name}/commits/filter")
    public List<Commit> filterCommits(
            @PathVariable String owner,
            @PathVariable String name,
            @RequestParam String author) {

        return commitService.filterCommitsByAuthor(
                owner, name, author);
    }

    @GetMapping("/repos/{owner}/{name}/commits/date")
    public List<Commit> filterCommitsByDate(
            @PathVariable String owner,
            @PathVariable String name,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate) {

        return commitService.filterCommitsByDate(
                owner, name, startDate, endDate);
    }
}
