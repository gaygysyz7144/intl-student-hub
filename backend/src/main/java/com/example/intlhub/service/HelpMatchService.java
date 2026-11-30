package com.example.intlhub.service;

import com.example.intlhub.dto.HelpMatchResponse;
import com.example.intlhub.dto.SeniorMatchResponse;
import com.example.intlhub.entity.Post;
import com.example.intlhub.entity.SeniorCandidate;
import com.example.intlhub.entity.Tag;
import com.example.intlhub.exception.ApiException;
import com.example.intlhub.mapper.PostMapper;
import com.example.intlhub.mapper.SeniorMapper;
import com.example.intlhub.mapper.TagMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// AI-assisted: rule-based matching of a HELP post to senior students (keywords -> tags -> seniors with that tag).
// No LLM: the output can only contain real senior users found by the database query.
@Service
public class HelpMatchService {

    static final int MAX_MATCHES = 5;

    private final PostMapper postMapper;
    private final TagMapper tagMapper;
    private final SeniorMapper seniorMapper;
    private final HelpKeywordExtractor extractor = new HelpKeywordExtractor();

    public HelpMatchService(PostMapper postMapper, TagMapper tagMapper, SeniorMapper seniorMapper) {
        this.postMapper = postMapper;
        this.tagMapper = tagMapper;
        this.seniorMapper = seniorMapper;
    }

    public HelpMatchResponse match(Long postId, Long userId, String role) {
        Post post = postMapper.findById(postId);
        if (post == null || !"ACTIVE".equals(post.getStatus())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Post not found");
        }
        // Only the author or an admin may see matches, so nobody can list all seniors through other people's posts.
        boolean isOwner = post.getUserId().equals(userId);
        boolean isAdmin = "ADMIN".equals(role);
        if (!isOwner && !isAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only match your own help requests");
        }
        if (!"HELP".equals(post.getCategory())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only HELP posts can be matched with senior students");
        }

        // Topics come from the text and from the tags the author chose for the post.
        Set<String> tagNames = new LinkedHashSet<>(extractor.tagNamesFor(post.getTitle() + " " + post.getContent()));
        for (Tag tag : tagMapper.findByPost(postId)) {
            tagNames.add(tag.getName());
        }
        if (tagNames.isEmpty()) {
            return new HelpMatchResponse(List.of(), List.of(),
                    "No clear topic found. Add tags to your post or describe what you need in more detail.");
        }

        List<String> names = new ArrayList<>(tagNames);
        List<SeniorMatchResponse> matches = seniorMapper
                .findSeniors(names, post.getUserId(), post.getCity(), MAX_MATCHES)
                .stream().map(SeniorMatchResponse::from).toList();
        String message = matches.isEmpty() ? "No senior student matches this request yet." : null;
        return new HelpMatchResponse(names, matches, message);
    }
}
