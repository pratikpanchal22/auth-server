package io.github.pratikpanchal22.authserver.domain;

public record AppTile(
        String clientId,
        String displayName,
        String icon,
        String launchUrl,
        String description
) {}
