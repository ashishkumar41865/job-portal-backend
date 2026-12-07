package com.jobportal.config;

import com.jobportal.entity.*;
import com.jobportal.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seeds demo users and jobs so the live demo is not empty. */
@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository users, JobRepository jobs, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            User employer = users.save(new User("Acme Hiring", "employer@demo.com", encoder.encode("Password@123"), Role.EMPLOYER));
            users.save(new User("Demo Candidate", "candidate@demo.com", encoder.encode("Password@123"), Role.CANDIDATE));
            add(jobs, employer, "Java Backend Developer", "Build REST APIs with Spring Boot and PostgreSQL.", "Acme Corp", "Bengaluru", 1200000.0);
            add(jobs, employer, "Frontend Engineer", "React and TypeScript for our dashboard.", "Acme Corp", "Remote", 1000000.0);
            add(jobs, employer, "DevOps Engineer", "CI/CD, Docker and cloud deployments.", "Acme Corp", "Hyderabad", 1400000.0);
        };
    }

    private void add(JobRepository repo, User emp, String t, String d, String c, String l, Double s) {
        Job j = new Job();
        j.setTitle(t); j.setDescription(d); j.setCompany(c); j.setLocation(l); j.setSalary(s); j.setEmployer(emp);
        repo.save(j);
    }
}
