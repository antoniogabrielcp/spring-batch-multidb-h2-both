package com.example.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class SpringBatchMultidbApplication implements CommandLineRunner {

    private final JobLauncher jobLauncher;
    private final Job personJob;

    public SpringBatchMultidbApplication(JobLauncher jobLauncher, Job personJob) {
        this.jobLauncher = jobLauncher;
        this.personJob = personJob;
    }

    public static void main(String[] args) {
        SpringApplication.run(SpringBatchMultidbApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 Iniciando job manualmente...");
        JobExecution execution = jobLauncher.run(personJob, new JobParameters());
        System.out.println("✅ Job finalizado com status: " + execution.getStatus());
    }
}
