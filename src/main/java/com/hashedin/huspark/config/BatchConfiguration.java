package com.hashedin.huspark.config;

import com.hashedin.huspark.batch.InvoiceProcessor;
import com.hashedin.huspark.batch.InvoiceWriter;
import com.hashedin.huspark.batch.ProviderInvoiceReader;
import com.hashedin.huspark.model.InvoiceData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(BatchConfiguration.class);

    @Autowired
    private ProviderInvoiceReader invoiceReader;

    @Autowired
    private InvoiceProcessor invoiceProcessor;

    @Autowired
    private InvoiceWriter invoiceWriter;

    @Bean
    public Job monthlyInvoiceJob(JobRepository jobRepository, Step invoiceStep) {
        logger.info("Creating monthly invoice job");
        return new JobBuilder("monthlyInvoiceJob", jobRepository)
                .start(invoiceStep)
                .build();
    }

    @Bean
    public Step invoiceStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        logger.info("Creating invoice step");
        return new StepBuilder("invoiceStep", jobRepository)
                .<InvoiceData, InvoiceData>chunk(10, transactionManager)
                .reader(invoiceReader)
                .processor(invoiceProcessor)
                .writer(invoiceWriter)
                .build();
    }
}