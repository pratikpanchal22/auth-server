package io.github.pratikpanchal22.authserver.controller;

import io.github.pratikpanchal22.authserver.domain.AppTile;
import io.github.pratikpanchal22.authserver.domain.ClientUiMetadata;
import io.github.pratikpanchal22.authserver.repository.ClientUiMetadataRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class AppsController {

    private final ClientUiMetadataRepository metadataRepository;
    private final JdbcTemplate jdbcTemplate;

    public AppsController(ClientUiMetadataRepository metadataRepository, JdbcTemplate jdbcTemplate) {
        this.metadataRepository = metadataRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/apps")
    public String apps(Model model) {
        Map<String, ClientUiMetadata> metaByClientId = metadataRepository.findAll()
                .stream()
                .collect(Collectors.toMap(ClientUiMetadata::getClientId, Function.identity()));

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT client_id, redirect_uris, post_logout_redirect_uris FROM oauth2_registered_client"
        );

        List<AppTile> apps = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String clientId = (String) row.get("client_id");
            ClientUiMetadata meta = metaByClientId.get(clientId);

            if (meta != null && !meta.isVisible()) continue;

            String displayName = meta != null ? meta.getDisplayName() : clientId;
            String icon        = meta != null ? meta.getIcon()        : "apps";
            String description = meta != null ? meta.getDescription() : null;
            String launchUrl   = meta != null
                    ? meta.getLaunchUrl()
                    : deriveBaseUrl((String) row.get("post_logout_redirect_uris"),
                                   (String) row.get("redirect_uris"));

            apps.add(new AppTile(clientId, displayName, icon, launchUrl, description));
        }

        apps.sort(Comparator.comparing(AppTile::displayName, String.CASE_INSENSITIVE_ORDER));
        model.addAttribute("apps", apps);
        return "apps";
    }

    private String deriveBaseUrl(String postLogoutUris, String redirectUris) {
        String candidate = firstEntry(postLogoutUris);
        if (candidate == null) candidate = firstEntry(redirectUris);
        if (candidate == null) return "#";
        try {
            URI uri = URI.create(candidate);
            int port = uri.getPort();
            return uri.getScheme() + "://" + uri.getHost() + (port > 0 ? ":" + port : "");
        } catch (Exception e) {
            return "#";
        }
    }

    private String firstEntry(String csv) {
        if (csv == null || csv.isBlank()) return null;
        String first = csv.split(",")[0].trim();
        return first.isEmpty() ? null : first;
    }
}
