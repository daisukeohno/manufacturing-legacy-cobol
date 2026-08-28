package com.mfg.lotmgmt.batch;

import com.mfg.lotmgmt.domain.LotRecord;
import com.mfg.lotmgmt.domain.LotRecordLayout;
import org.springframework.batch.item.file.LineMapper;

/** 1000-READ: turns one fixed length line of LOTIN into a {@link LotRecord}. */
public class LotRecordLineMapper implements LineMapper<LotRecord> {

    @Override
    public LotRecord mapLine(String line, int lineNumber) {
        String record = stripTrailingBlanks(line);
        return LotRecordLayout.forRecordLength(record.length()).parse(record);
    }

    private static String stripTrailingBlanks(String line) {
        int end = line.length();
        while (end > 0 && (line.charAt(end - 1) == ' ' || line.charAt(end - 1) == '\r')) {
            end--;
        }
        return line.substring(0, end);
    }
}
