package com.jobportal.dto;

import com.jobportal.entity.Job;
import java.time.LocalDateTime;

public record JobResponse(Long id, String title, String description, String company,
                          String location, Double salary, String employerName, LocalDateTime createdAt) {
    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getCompany(),
                j.getLocation(), j.getSalary(), j.getEmployer().getName(), j.getCreatedAt());
    }
}
