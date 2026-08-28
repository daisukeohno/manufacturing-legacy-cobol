package com.mfg.lotmgmt.batch;

import com.mfg.lotmgmt.domain.LotRecord;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.batch.item.ItemProcessor;

/** 2000-CALC and 3000-JUDGE of cobol/LOTMGMT.cbl. */
public class LotJudgeProcessor implements ItemProcessor<LotRecord, LotRecord> {

    private static final int RATE_SCALE = 2;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private static final BigDecimal INJ_TMPMX_LIMIT = new BigDecimal("215.5");
    private static final BigDecimal INJ_TMPMN_LIMIT = new BigDecimal("180.0");
    private static final BigDecimal INJ_RJRATE_C = new BigDecimal("8.00");
    private static final BigDecimal INJ_RJRATE_B = new BigDecimal("3.00");
    private static final BigDecimal INJ_HUMPCT_LIMIT = new BigDecimal("65.0");
    private static final BigDecimal INJ_RJRATE_HUM = new BigDecimal("1.50");

    private static final BigDecimal PRS_PRSMX_LIMIT = new BigDecimal("1250.00");
    private static final BigDecimal PRS_RJRATE_C = new BigDecimal("5.00");
    private static final BigDecimal PRS_RJRATE_B = new BigDecimal("2.00");

    private static final BigDecimal DFLT_RJRATE_C = new BigDecimal("10.00");
    private static final BigDecimal DFLT_RJRATE_B = new BigDecimal("4.00");

    private static final String CLCD_INJECTION = "01";
    private static final String CLCD_PRESS = "02";

    @Override
    public LotRecord process(LotRecord item) {
        calc(item);
        judge(item);
        return item;
    }

    /** 2000-CALC. */
    void calc(LotRecord rec) {
        if (rec.getQtyPrd() == 0) {
            rec.setRjRate(zeroRate());
            rec.setRwRate(zeroRate());
            return;
        }
        rec.setRjRate(rate(rec.getQtyRj(), rec.getQtyPrd()));
        rec.setRwRate(rate(rec.getQtyRwk(), rec.getQtyPrd()));
        rec.setNetQty(rec.getQtyPrd() - rec.getQtyRj() - rec.getQtyRwk());
    }

    /** COMPUTE ... ROUNDED into PIC 9(03)V9(02). */
    private static BigDecimal rate(int quantity, int produced) {
        return BigDecimal.valueOf(quantity)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(produced), RATE_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal zeroRate() {
        return BigDecimal.ZERO.setScale(RATE_SCALE);
    }

    /** 3000-JUDGE. */
    void judge(LotRecord rec) {
        if (CLCD_INJECTION.equals(rec.getClCd())) {
            judgeInjection(rec);
        } else if (CLCD_PRESS.equals(rec.getClCd())) {
            judgePress(rec);
        } else {
            judgeDefault(rec);
        }
    }

    /** 3100-JUDGE-INJ. */
    private void judgeInjection(LotRecord rec) {
        if (greaterThan(rec.getTmpMx(), INJ_TMPMX_LIMIT)) {
            rec.setRank(LotRecord.RANK_C);
            return;
        }
        if (lessThan(rec.getTmpMn(), INJ_TMPMN_LIMIT)) {
            rec.setRank(LotRecord.RANK_C);
            return;
        }
        if (greaterThan(rec.getRjRate(), INJ_RJRATE_C)) {
            rec.setRank(LotRecord.RANK_C);
        } else if (greaterThan(rec.getRjRate(), INJ_RJRATE_B)) {
            rec.setRank(LotRecord.RANK_B);
        } else if (greaterThan(rec.getHumPct(), INJ_HUMPCT_LIMIT)
                && greaterThan(rec.getRjRate(), INJ_RJRATE_HUM)) {
            rec.setRank(LotRecord.RANK_B);
        } else {
            rec.setRank(LotRecord.RANK_A);
        }
    }

    /** 3200-JUDGE-PRS. */
    private void judgePress(LotRecord rec) {
        if (greaterThan(rec.getPrsMx(), PRS_PRSMX_LIMIT)) {
            rec.setRank(LotRecord.RANK_HOLD);
            rec.setInspFlg("Y");
            return;
        }
        if (greaterThan(rec.getRjRate(), PRS_RJRATE_C)) {
            rec.setRank(LotRecord.RANK_C);
        } else if (greaterThan(rec.getRjRate(), PRS_RJRATE_B)) {
            rec.setRank(LotRecord.RANK_B);
        } else {
            rec.setRank(LotRecord.RANK_A);
        }
    }

    /** 3300-JUDGE-DFLT. */
    private void judgeDefault(LotRecord rec) {
        if (greaterThan(rec.getRjRate(), DFLT_RJRATE_C)) {
            rec.setRank(LotRecord.RANK_C);
        } else if (greaterThan(rec.getRjRate(), DFLT_RJRATE_B)) {
            rec.setRank(LotRecord.RANK_B);
        } else {
            rec.setRank(LotRecord.RANK_A);
        }
    }

    private static boolean greaterThan(BigDecimal value, BigDecimal limit) {
        return value != null && value.compareTo(limit) > 0;
    }

    private static boolean lessThan(BigDecimal value, BigDecimal limit) {
        return value != null && value.compareTo(limit) < 0;
    }
}
