package org.enviro.ccae.webhook.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubPushPayload(
        String ref,
        Repository repository,
        Pusher pusher,
        String compare
) {
    public record Repository(
            Long id,
            String name,
            @JsonProperty("clone_url") String cloneUrl,
            @JsonProperty("html_url") String htmlUrl
    ) {}

    public record Pusher(
            String name,
            String email
    ) {}
}
