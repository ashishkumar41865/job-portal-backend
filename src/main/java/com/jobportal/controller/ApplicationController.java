package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService apps;
    public ApplicationController(ApplicationService apps) { this.apps = apps; }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    public List<ApplicationResponse> mine(Authentication auth) { return apps.mine(auth.getName()); }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ApplicationResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest r,
                                            Authentication auth) {
        return apps.updateStatus(id, auth.getName(), r.status());
    }
}
