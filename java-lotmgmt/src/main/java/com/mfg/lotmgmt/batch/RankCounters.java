package com.mfg.lotmgmt.batch;

import com.mfg.lotmgmt.domain.LotRecord;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** WS-CNT-A / WS-CNT-B / WS-CNT-C / WS-CNT-HOLD. */
public class RankCounters {

    private final Map<String, AtomicInteger> counters = Map.of(
            LotRecord.RANK_A, new AtomicInteger(),
            LotRecord.RANK_B, new AtomicInteger(),
            LotRecord.RANK_C, new AtomicInteger(),
            LotRecord.RANK_HOLD, new AtomicInteger());

    /** EVALUATE LT-RANK: anything that is not A, B or C is counted as HOLD (WHEN OTHER). */
    public void count(String rank) {
        AtomicInteger counter = counters.get(rank);
        if (counter == null) {
            counter = counters.get(LotRecord.RANK_HOLD);
        }
        counter.incrementAndGet();
    }

    public int get(String rank) {
        return counters.get(rank).get();
    }

    public void reset() {
        counters.values().forEach(counter -> counter.set(0));
    }

    @Override
    public String toString() {
        return "A=" + get(LotRecord.RANK_A)
                + " B=" + get(LotRecord.RANK_B)
                + " C=" + get(LotRecord.RANK_C)
                + " HOLD=" + get(LotRecord.RANK_HOLD);
    }
}
