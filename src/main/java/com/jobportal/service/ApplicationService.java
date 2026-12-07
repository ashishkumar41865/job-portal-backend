package com.jobportal.service;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.*;
import com.jobportal.exception.*;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ApplicationService {
    private final ApplicationRepository apps;
    private final UserRepository users;
    private final JobService jobService;

    public ApplicationService(ApplicationRepository apps, UserRepository users, JobService jobService) {
        this.apps = apps; this.users = users; this.jobService = jobService;
    }

    public ApplicationResponse apply(Long jobId, String email, String coverLetter) {
        Job job = jobService.find(jobId);
        User candidate = users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (apps.existsByJobIdAndCandidateId(jobId, candidate.getId()))
            throw new BadRequestException("You have already applied to this job");
        JobApplication a = new JobApplication();
        a.setJob(job); a.setCandidate(candidate); a.setCoverLetter(coverLetter);
        return ApplicationResponse.from(apps.save(a));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> mine(String email) {
        return apps.findByCandidateEmailOrderByAppliedAtDesc(email).stream().map(ApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> forJob(Long jobId, String employerEmail) {
        jobService.owned(jobId, employerEmail);
        return apps.findByJobIdOrderByAppliedAtDesc(jobId).stream().map(ApplicationResponse::from).toList();
    }

    public ApplicationResponse updateStatus(Long appId, String employerEmail, ApplicationStatus status) {
        JobApplication a = apps.findById(appId).orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!a.getJob().getEmployer().getEmail().equals(employerEmail))
            throw new ForbiddenException("You do not own this job");
        a.setStatus(status);
        return ApplicationResponse.from(apps.save(a));
    }
}
