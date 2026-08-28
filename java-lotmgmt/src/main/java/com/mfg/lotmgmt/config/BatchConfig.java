package com.mfg.lotmgmt.config;

import com.mfg.lotmgmt.batch.LotJudgeProcessor;
import com.mfg.lotmgmt.batch.LotRecordLineMapper;
import com.mfg.lotmgmt.batch.LotRecordWriter;
import com.mfg.lotmgmt.batch.RankCounters;
import com.mfg.lotmgmt.domain.LotRecord;
import com.mfg.lotmgmt.domain.LotRecordLayout;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

/** 0000-MAIN: read LOTIN, calculate, judge and write, until end of file. */
@Configuration
@EnableConfigurationProperties(LotmgmtProperties.class)
public class BatchConfig {

    private static final Logger log = LoggerFactory.getLogger(BatchConfig.class);

    @Bean
    public FlatFileItemReader<LotRecord> lotItemReader(LotmgmtProperties properties) {
        return new FlatFileItemReaderBuilder<LotRecord>()
                .name("lotItemReader")
                .resource(new FileSystemResource(properties.getInputFile()))
                .lineMapper(new LotRecordLineMapper())
                .strict(true)
                .build();
    }

    @Bean
    public LotJudgeProcessor lotItemProcessor() {
        return new LotJudgeProcessor();
    }

    @Bean
    public RankCounters rankCounters() {
        return new RankCounters();
    }

    @Bean
    public LotRecordWriter lotItemWriter(LotmgmtProperties properties, RankCounters rankCounters) {
        return new LotRecordWriter(
                fixedLengthWriter("rankedItemWriter", properties.getOutputFile()),
                fixedLengthWriter("errorItemWriter", properties.getErrorFile()),
                rankCounters);
    }

    private static FlatFileItemWriter<LotRecord> fixedLengthWriter(String name, String path) {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        return new FlatFileItemWriterBuilder<LotRecord>()
                .name(name)
                .resource(new FileSystemResource(file))
                .lineAggregator(record ->
                        LotRecordLayout.forRecordLength(record.getSourceLength()).format(record))
                .build();
    }

    @Bean
    public Step lotRankStep(JobRepository jobRepository,
                            PlatformTransactionManager transactionManager,
                            LotmgmtProperties properties,
                            FlatFileItemReader<LotRecord> lotItemReader,
                            LotJudgeProcessor lotItemProcessor,
                            LotRecordWriter lotItemWriter) {
        return new StepBuilder("lotRankStep", jobRepository)
                .<LotRecord, LotRecord>chunk(properties.getChunkSize(), transactionManager)
                .reader(lotItemReader)
                .processor(lotItemProcessor)
                .writer(lotItemWriter)
                .build();
    }

    @Bean
    public Job lotRankJob(JobRepository jobRepository, Step lotRankStep, RankCounters rankCounters) {
        return new JobBuilder("lotRankJob", jobRepository)
                .listener(new JobExecutionListener() {
                    @Override
                    public void beforeJob(JobExecution jobExecution) {
                        rankCounters.reset();
                    }

                    @Override
                    public void afterJob(JobExecution jobExecution) {
                        log.info("{}", rankCounters);
                    }
                })
                .start(lotRankStep)
                .build();
    }
}
