package com.example.batch.job;

import com.example.batch.model.Person;
import com.example.batch.repo.PersonRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Arrays;
import java.util.List;

@Configuration
public class PersonJobConfig {

    // Tasklet step: inserts data using PersonRepository (app datasource)
    @Bean
    public Step insertPersonStep(JobRepository jobRepository,
                                 @Qualifier("appTransactionManager") PlatformTransactionManager txManager,
                                 PersonRepository personRepository) {

        Tasklet tasklet = (contribution, chunkContext) -> {
            List<Person> people = Arrays.asList(
                    new Person(null, "Alice", 30),
                    new Person(null, "Bob", 25),
                    new Person(null, "Charlie", 40)
            );
            personRepository.saveAll(people);
            System.out.println("✅ Dados inseridos com sucesso via PersonRepository");
            return RepeatStatus.FINISHED;
        };

        return new StepBuilder("insertPersonStep", jobRepository)
                .tasklet(tasklet, txManager)
                .build();
    }

    // Chunk step: reads from app datasource and writes to console
    @Bean
    public Step readPersonStep(JobRepository jobRepository,
                               @Qualifier("appTransactionManager") PlatformTransactionManager txManager,
                               @Qualifier("appEntityManagerFactory") EntityManagerFactory emf) {

        JpaPagingItemReader<Person> reader = new JpaPagingItemReaderBuilder<Person>()
                .name("personReader")
                .entityManagerFactory(emf)
                .queryString("SELECT p FROM Person p")
                .pageSize(10)
                .build();

        ItemWriter<Person> writer = items -> {
            System.out.println("➡ Imprimindo registros encontrados:");
            if (items.isEmpty()) {
                System.out.println("⚠ Nenhum registro encontrado!");
            } else {
                for (Person p : items) {
                    System.out.println("Person -> " + p.getId() + " | " + p.getName() + " | " + p.getAge());
                }
            }
        };

        return new StepBuilder("readPersonStep", jobRepository)
                .<Person, Person>chunk(10, txManager)
                .reader(reader)
                .writer(writer)
                .build();
    }

    @Bean
    public Job personJob(JobRepository jobRepository,
                         Step insertPersonStep,
                         Step readPersonStep) {
        return new JobBuilder("personJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(insertPersonStep)
                .next(readPersonStep)
                .build();
    }
}
