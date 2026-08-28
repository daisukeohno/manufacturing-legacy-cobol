package com.mfg.lotmgmt.batch;

import com.mfg.lotmgmt.domain.LotRecord;
import java.util.ArrayList;
import java.util.List;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.ItemStreamWriter;
import org.springframework.batch.item.file.FlatFileItemWriter;

/**
 * 4000-WRITE: every record goes to LOTOUT, ranks C and HOLD are also written to ERROUT
 * (WHEN 'C' and WHEN OTHER of the COBOL EVALUATE).
 */
public class LotRecordWriter implements ItemStreamWriter<LotRecord> {

    private final FlatFileItemWriter<LotRecord> rankedWriter;
    private final FlatFileItemWriter<LotRecord> errorWriter;
    private final RankCounters counters;

    public LotRecordWriter(FlatFileItemWriter<LotRecord> rankedWriter,
                           FlatFileItemWriter<LotRecord> errorWriter,
                           RankCounters counters) {
        this.rankedWriter = rankedWriter;
        this.errorWriter = errorWriter;
        this.counters = counters;
    }

    @Override
    public void write(Chunk<? extends LotRecord> chunk) throws Exception {
        List<LotRecord> errors = new ArrayList<>();
        for (LotRecord record : chunk) {
            counters.count(record.getRank());
            if (LotRecord.RANK_C.equals(record.getRank()) || !isGraded(record.getRank())) {
                errors.add(record);
            }
        }
        if (!errors.isEmpty()) {
            errorWriter.write(new Chunk<>(errors));
        }
        rankedWriter.write(chunk);
    }

    private static boolean isGraded(String rank) {
        return LotRecord.RANK_A.equals(rank) || LotRecord.RANK_B.equals(rank)
                || LotRecord.RANK_C.equals(rank);
    }

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        rankedWriter.open(executionContext);
        errorWriter.open(executionContext);
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        rankedWriter.update(executionContext);
        errorWriter.update(executionContext);
    }

    @Override
    public void close() throws ItemStreamException {
        try {
            rankedWriter.close();
        } finally {
            errorWriter.close();
        }
    }
}
