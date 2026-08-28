package com.mfg.lotmgmt.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.mfg.lotmgmt.domain.LotRecord;
import com.mfg.lotmgmt.domain.LotRecordLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Runs the whole job on data/lotmastr_daily.dat, the way jcl/RUNLOT.jcl does. */
@SpringBatchTest
@SpringBootTest(properties = {"spring.batch.job.enabled=false"})
class LotRankJobTest {

    @TempDir
    static Path outputDir;

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private RankCounters rankCounters;

    @DynamicPropertySource
    static void files(DynamicPropertyRegistry registry) {
        registry.add("lotmgmt.input-file", () -> Path.of("..", "data", "lotmastr_daily.dat").toString());
        registry.add("lotmgmt.output-file", () -> outputDir.resolve("lotmastr_ranked.dat").toString());
        registry.add("lotmgmt.error-file", () -> outputDir.resolve("lotmastr_errors.dat").toString());
    }

    @Test
    void ranksEverySampleLotAndCopiesTheRejectsToTheErrorFile() throws Exception {
        JobParameters parameters = new JobParametersBuilder()
                .addLong("run", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(parameters);

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        List<String> ranked = Files.readAllLines(outputDir.resolve("lotmastr_ranked.dat"),
                StandardCharsets.ISO_8859_1);
        List<String> errors = Files.readAllLines(outputDir.resolve("lotmastr_errors.dat"),
                StandardCharsets.ISO_8859_1);

        assertThat(ranked).hasSize(6).allSatisfy(line ->
                assertThat(line).hasSize(LotRecordLayout.OUTPUT_LENGTH));
        assertThat(ranked).extracting(LotRankJobTest::rankOf)
                .containsExactly("C", "C", "C", "A", "C", "C");
        assertThat(errors).hasSize(5);
        assertThat(rankCounters.get(LotRecord.RANK_A)).isEqualTo(1);
        assertThat(rankCounters.get(LotRecord.RANK_B)).isZero();
        assertThat(rankCounters.get(LotRecord.RANK_C)).isEqualTo(5);
        assertThat(rankCounters.get(LotRecord.RANK_HOLD)).isZero();
    }

    /**
     * The rank byte sits 18 bytes before the end of the record, whose length depends on the width
     * of the rework quantity, so it is located from the trailing class code of the record.
     */
    private static String rankOf(String line) {
        String record = line.stripTrailing();
        return record.substring(record.length() - 18, record.length() - 17);
    }
}
