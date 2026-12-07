package com.jobportal.controller;

import com.jobportal.dto.*;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class JobController {
    private final JobService jobs;
    private final ApplicationService apps;

    public JobController(JobService jobs, ApplicationService apps) { this.jobs = jobs; this.apps = apps; }

    @GetMapping("/jobs")
    public PageResponse<JobResponse> search(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String location,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return jobs.search(keyword, location, page, size);
    }

    @GetMapping("/jobs/{id}")
    public JobResponse get(@PathVariable Long id) { return jobs.get(id); }

    @PostMapping("/jobs")
    @PreAuthorize("hasRole('EMPLOYER')")
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest r, Authentication auth) {
        return jobs.create(auth.getName(), r);
    }

    @PutMapping("/jobs/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest r, Authentication auth) {
        return jobs.update(id, auth.getName(), r);
    }

    @DeleteMapping("/jobs/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication auth) { jobs.delete(id, auth.getName()); }

    @GetMapping("/employer/jobs")
    @PreAuthorize("hasRole('EMPLOYER')")
    public List<JobResponse> myJobs(Authentication auth) { return jobs.myJobs(auth.getName()); }

    @PostMapping("/jobs/{id}/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable Long id, @Valid @RequestBody(required = false) ApplyRequest r,
                                     Authentication auth) {
        return apps.apply(id, auth.getName(), r == null ? null : r.coverLetter());
    }

    @GetMapping("/jobs/{id}/applications")
    @PreAuthorize("hasRole('EMPLOYER')")
    public List<ApplicationResponse> applicants(@PathVariable Long id, Authentication auth) {
        return apps.forJob(id, auth.getName());
    }
}
