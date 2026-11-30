package com.example.intlhub.entity;

// AI-assisted: one senior student found by the matching query (not a full user row, so no email or password hash)
public class SeniorCandidate {
    private Long id;
    private String username;
    private String nationality;
    private String city;
    private Integer matchCount;
    private String matchedTags; // comma separated tag names, built by GROUP_CONCAT

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Integer getMatchCount() { return matchCount; }
    public void setMatchCount(Integer matchCount) { this.matchCount = matchCount; }
    public String getMatchedTags() { return matchedTags; }
    public void setMatchedTags(String matchedTags) { this.matchedTags = matchedTags; }
}
