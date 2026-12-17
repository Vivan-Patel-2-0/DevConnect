package com.devconnect.DevConnect.dto.project;

import java.util.List;

/** A PATCH payload that tracks field presence separately from a supplied null value. */
public class ProjectPatchRequestDTO {
    private String projectTitle, description, githubUrl;
    private Long ownerId;
    private List<Long> techStackIds;
    private boolean projectTitleSet, descriptionSet, githubUrlSet, ownerIdSet, techStackIdsSet;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String value) { projectTitle = value; projectTitleSet = true; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; descriptionSet = true; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String value) { githubUrl = value; githubUrlSet = true; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long value) { ownerId = value; ownerIdSet = true; }
    public List<Long> getTechStackIds() { return techStackIds; }
    public void setTechStackIds(List<Long> value) { techStackIds = value; techStackIdsSet = true; }
    public boolean hasProjectTitle() { return projectTitleSet; }
    public boolean hasDescription() { return descriptionSet; }
    public boolean hasGithubUrl() { return githubUrlSet; }
    public boolean hasOwnerId() { return ownerIdSet; }
    public boolean hasTechStackIds() { return techStackIdsSet; }
}
