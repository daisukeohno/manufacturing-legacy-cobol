package com.mfg.lotmgmt.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.mfg.lotmgmt.domain.LotRecord;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LotJudgeProcessorTest {

    private final LotJudgeProcessor processor = new LotJudgeProcessor();

    private static LotRecord record(String clCd, int qtyPrd, int qtyRj, String tmpMx, String tmpMn,
                                    String humPct, String prsMx) {
        LotRecord rec = new LotRecord();
        rec.setClCd(clCd);
        rec.setQtyPrd(qtyPrd);
        rec.setQtyRj(qtyRj);
        rec.setQtyRwk(0);
        rec.setTmpMx(new BigDecimal(tmpMx));
        rec.setTmpMn(new BigDecimal(tmpMn));
        rec.setHumPct(new BigDecimal(humPct));
        rec.setPrsMx(new BigDecimal(prsMx));
        rec.setInspFlg(" ");
        return rec;
    }

    private static LotRecord injection(int qtyPrd, int qtyRj, String tmpMx, String tmpMn, String humPct) {
        return record("01", qtyPrd, qtyRj, tmpMx, tmpMn, humPct, "0.00");
    }

    private static LotRecord press(int qtyPrd, int qtyRj, String prsMx) {
        return record("02", qtyPrd, qtyRj, "200.0", "200.0", "50.0", prsMx);
    }

    private String rank(LotRecord rec) {
        return processor.process(rec).getRank();
    }

    @Test
    void calculatesRatesAndNetQuantityLikeCobol() {
        LotRecord rec = injection(10000, 355, "200.0", "200.0", "50.0");
        rec.setQtyRwk(125);

        processor.process(rec);

        assertThat(rec.getRjRate()).isEqualByComparingTo("3.55");
        assertThat(rec.getRwRate()).isEqualByComparingTo("1.25");
        assertThat(rec.getNetQty()).isEqualTo(10000 - 355 - 125);
    }

    @Test
    void skipsTheRateCalculationWhenNothingWasProduced() {
        LotRecord rec = injection(0, 0, "200.0", "200.0", "50.0");

        processor.process(rec);

        assertThat(rec.getRjRate()).isEqualByComparingTo("0.00");
        assertThat(rec.getRwRate()).isEqualByComparingTo("0.00");
        assertThat(rec.getNetQty()).isZero();
        assertThat(rec.getRank()).isEqualTo(LotRecord.RANK_A);
    }

    @ParameterizedTest(name = "{0}/{1} -> {2}")
    @CsvSource({
            // exact halves round away from zero, like COMPUTE ... ROUNDED
            "40000, 1202, 3.01",
            "40000, 1201, 3.00",
            "16000,  500, 3.13",
            " 8000,  120, 1.50",
            " 3000,    1, 0.03",
            "  700,    1, 0.14",
    })
    void roundsTheRejectRateHalfUpToTwoDecimals(int qtyPrd, int qtyRj, String expected) {
        LotRecord rec = injection(qtyPrd, qtyRj, "200.0", "200.0", "50.0");

        processor.process(rec);

        assertThat(rec.getRjRate()).isEqualByComparingTo(expected);
        assertThat(rec.getRjRate().scale()).isEqualTo(2);
    }

    @Test
    void injectionRanksCWhenTheMaximumTemperatureIsExceeded() {
        assertThat(rank(injection(10000, 0, "215.6", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_C);
        assertThat(rank(injection(10000, 0, "215.5", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_A);
    }

    @Test
    void injectionRanksCWhenTheMinimumTemperatureIsTooLow() {
        assertThat(rank(injection(10000, 0, "200.0", "179.9", "50.0"))).isEqualTo(LotRecord.RANK_C);
        assertThat(rank(injection(10000, 0, "200.0", "180.0", "50.0"))).isEqualTo(LotRecord.RANK_A);
    }

    @Test
    void injectionTemperatureWinsOverTheRejectRate() {
        // a rate that would be an A, but the lot is too hot
        assertThat(rank(injection(10000, 0, "220.0", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_C);
    }

    @Test
    void injectionRanksOnTheRejectRateThresholds() {
        assertThat(rank(injection(10000, 801, "200.0", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_C);
        assertThat(rank(injection(10000, 800, "200.0", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_B);
        assertThat(rank(injection(10000, 301, "200.0", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_B);
        assertThat(rank(injection(10000, 300, "200.0", "200.0", "50.0"))).isEqualTo(LotRecord.RANK_A);
    }

    @Test
    void injectionCombinesHumidityWithTheRejectRate() {
        assertThat(rank(injection(10000, 151, "200.0", "200.0", "65.1"))).isEqualTo(LotRecord.RANK_B);
        // humidity on the threshold is not "greater than"
        assertThat(rank(injection(10000, 151, "200.0", "200.0", "65.0"))).isEqualTo(LotRecord.RANK_A);
        // rate on the threshold is not "greater than"
        assertThat(rank(injection(10000, 150, "200.0", "200.0", "65.1"))).isEqualTo(LotRecord.RANK_A);
    }

    @Test
    void pressHoldsTheLotAndFlagsItForInspectionAboveThePressureLimit() {
        LotRecord rec = press(10000, 0, "1250.01");

        processor.process(rec);

        assertThat(rec.getRank()).isEqualTo(LotRecord.RANK_HOLD);
        assertThat(rec.getInspFlg()).isEqualTo("Y");
    }

    @Test
    void pressDoesNotHoldOnThePressureThreshold() {
        LotRecord rec = press(10000, 0, "1250.00");

        processor.process(rec);

        assertThat(rec.getRank()).isEqualTo(LotRecord.RANK_A);
        assertThat(rec.getInspFlg()).isEqualTo(" ");
    }

    @Test
    void pressRanksOnItsOwnRejectRateThresholds() {
        assertThat(rank(press(10000, 501, "100.00"))).isEqualTo(LotRecord.RANK_C);
        assertThat(rank(press(10000, 500, "100.00"))).isEqualTo(LotRecord.RANK_B);
        assertThat(rank(press(10000, 201, "100.00"))).isEqualTo(LotRecord.RANK_B);
        assertThat(rank(press(10000, 200, "100.00"))).isEqualTo(LotRecord.RANK_A);
    }

    @Test
    void unknownClassCodesUseTheDefaultThresholds() {
        assertThat(rank(record("03", 10000, 1001, "999.9", "0.0", "99.9", "9999.99")))
                .isEqualTo(LotRecord.RANK_C);
        assertThat(rank(record("03", 10000, 1000, "999.9", "0.0", "99.9", "9999.99")))
                .isEqualTo(LotRecord.RANK_B);
        assertThat(rank(record("99", 10000, 401, "999.9", "0.0", "99.9", "9999.99")))
                .isEqualTo(LotRecord.RANK_B);
        assertThat(rank(record("99", 10000, 400, "999.9", "0.0", "99.9", "9999.99")))
                .isEqualTo(LotRecord.RANK_A);
    }
}
