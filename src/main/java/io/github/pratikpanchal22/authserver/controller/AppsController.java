package io.github.pratikpanchal22.authserver.controller;

import io.github.pratikpanchal22.authserver.domain.ClientUiMetadata;
import io.github.pratikpanchal22.authserver.repository.ClientUiMetadataRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AppsController {

    private final ClientUiMetadataRepository metadataRepository;

    public AppsController(ClientUiMetadataRepository metadataRepository) {
        this.metadataRepository = metadataRepository;
    }

    @GetMapping("/apps")
    public String apps(Model model) {
        List<ClientUiMetadata> apps = metadataRepository.findAllByVisibleTrue(Sort.by("displayName"));
        model.addAttribute("apps", apps);
        return "apps";
    }
}
