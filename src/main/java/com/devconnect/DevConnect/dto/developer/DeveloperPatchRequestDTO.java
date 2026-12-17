package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/** A PATCH payload that tracks field presence separately from a supplied null value. */
public class DeveloperPatchRequestDTO {
    private String name, email, phoneNumber, bio, githubUrl, linkedInUrl;
    private Double yearsOfExperience;
    private List<Long> skillIds;
    private boolean nameSet, emailSet, phoneNumberSet, bioSet, githubUrlSet, linkedInUrlSet, yearsOfExperienceSet, skillIdsSet;

    public String getName() { return name; }
    public void setName(String value) { name = value; nameSet = true; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; emailSet = true; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String value) { phoneNumber = value; phoneNumberSet = true; }
    public String getBio() { return bio; }
    public void setBio(String value) { bio = value; bioSet = true; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String value) { githubUrl = value; githubUrlSet = true; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String value) { linkedInUrl = value; linkedInUrlSet = true; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double value) { yearsOfExperience = value; yearsOfExperienceSet = true; }
    public List<Long> getSkillIds() { return skillIds; }
    public void setSkillIds(List<Long> value) { skillIds = value; skillIdsSet = true; }
    public boolean hasName() { return nameSet; }
    public boolean hasEmail() { return emailSet; }
    public boolean hasPhoneNumber() { return phoneNumberSet; }
    public boolean hasBio() { return bioSet; }
    public boolean hasGithubUrl() { return githubUrlSet; }
    public boolean hasLinkedInUrl() { return linkedInUrlSet; }
    public boolean hasYearsOfExperience() { return yearsOfExperienceSet; }
    public boolean hasSkillIds() { return skillIdsSet; }
}
