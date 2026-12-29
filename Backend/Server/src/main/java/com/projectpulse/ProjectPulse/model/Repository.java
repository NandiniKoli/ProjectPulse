package com.projectpulse.ProjectPulse.model;

import jakarta.persistence.*;

@Entity
@Table(name = "github_repositories",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"owner", "name"}))
public class Repository {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String owner;
    private String name;
    private String description;
    private int stars;
    private int forks;
    private int openIssues;
    private String defaultBranch;
    private String htmlUrl;

    public Repository() {}

    public Long getId() { return id; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }

    public int getForks() { return forks; }
    public void setForks(int forks) { this.forks = forks; }

    public int getOpenIssues() { return openIssues; }
    public void setOpenIssues(int openIssues) {
        this.openIssues = openIssues;
    }

    public String getDefaultBranch() { return defaultBranch; }
    public void setDefaultBranch(String defaultBranch) {
        this.defaultBranch = defaultBranch;
    }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }
}