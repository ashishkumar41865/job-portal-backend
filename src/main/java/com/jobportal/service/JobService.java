package com.jobportal.service;

import com.jobportal.dto.*;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.exception.ForbiddenException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JobService {
    private final JobRepository jobs;
    private final UserRepository users;

    public JobService(JobRepository jobs, UserRepository users) { this.jobs = jobs; this.users = users; }

    @Transactional(readOnly = true)
    public PageResponse<JobResponse> search(String keyword, String location, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("createdAt").descending());
        return PageResponse.from(jobs.search(keyword == null ? "" : keyword, location == null ? "" : location, pageable)
                .map(JobResponse::from));
    }

    @Transactional(readOnly = true)
    public JobResponse get(Long id) { return JobResponse.from(find(id)); }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs(String email) {
        return jobs.findByEmployerEmailOrderByCreatedAtDesc(email).stream().map(JobResponse::from).toList();
    }

    public JobResponse create(String email, JobRequest r) {
        User employer = users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Job j = new Job();
        j.setEmployer(employer);
        fill(j, r);
        return JobResponse.from(jobs.save(j));
    }

    public JobResponse update(Long id, String email, JobRequest r) {
        Job j = owned(id, email);
        fill(j, r);
        return JobResponse.from(jobs.save(j));
    }

    public void delete(Long id, String email) { jobs.delete(owned(id, email)); }

    public Job find(Long id) {
        return jobs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job " + id + " not found"));
    }

    public Job owned(Long id, String email) {
        Job j = find(id);
        if (!j.getEmployer().getEmail().equals(email)) throw new ForbiddenException("You do not own this job");
        return j;
    }

    private void fill(Job j, JobRequest r) {
        j.setTitle(r.title()); j.setDescription(r.description());
        j.setCompany(r.company()); j.setLocation(r.location()); j.setSalary(r.salary());
    }
}
