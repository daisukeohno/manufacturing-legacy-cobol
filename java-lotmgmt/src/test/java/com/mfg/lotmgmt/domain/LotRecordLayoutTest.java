package com.mfg.lotmgmt.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks the offsets against the real bytes of data/lotmastr_daily.dat. */
class LotRecordLayoutTest {

    static final Path SAMPLE_DATA = Path.of("..", "data", "lotmastr_daily.dat");

    static List<String> sampleLines() throws IOException {
        return Files.readAllLines(SAMPLE_DATA, StandardCharsets.ISO_8859_1).stream()
                .filter(line -> !line.isBlank())
                .toList();
    }

    static LotRecord parse(String line) {
        return LotRecordLayout.forRecordLength(line.length()).parse(line);
    }

    @Test
    void parsesTheShortFirstRecord() throws IOException {
        LotRecord rec = parse(sampleLines().get(0));

        assertThat(rec.getLotNo()).isEqualTo("L20260701A");
        assertThat(rec.getProdCd()).isEqualTo("01BX0812");
        assertThat(rec.getLineCd()).isEqualTo("310");
        assertThat(rec.getQtyPrd()).isEqualTo(24500);
        assertThat(rec.getQtyRj()).isEqualTo(1200);
        assertThat(rec.getQtyRwk()).isEqualTo(2);
        assertThat(rec.getTmpMx()).isEqualByComparingTo("218.0");
        assertThat(rec.getTmpMn()).isEqualByComparingTo("217.5");
        assertThat(rec.getHumPct()).isEqualByComparingTo("65.0");
        assertThat(rec.getPrsMx()).isEqualByComparingTo("120.00");
        assertThat(rec.getInspFlg()).isEqualTo(" ");
        assertThat(rec.getOprId()).isEqualTo("SUZUK ");
        assertThat(rec.getYmd()).isEqualTo("20260701");
        assertThat(rec.getClCd()).isEqualTo("01");
    }

    @Test
    void parsesTheLastRecord() throws IOException {
        List<String> lines = sampleLines();
        LotRecord rec = parse(lines.get(lines.size() - 1));

        assertThat(rec.getLotNo()).isEqualTo("L20260702A");
        assertThat(rec.getQtyPrd()).isEqualTo(12000);
        assertThat(rec.getQtyRj()).isEqualTo(3500);
        assertThat(rec.getQtyRwk()).isEqualTo(100);
        assertThat(rec.getTmpMx()).isEqualByComparingTo("219.0");
        assertThat(rec.getTmpMn()).isEqualByComparingTo("181.0");
        assertThat(rec.getHumPct()).isEqualByComparingTo("70.0");
        assertThat(rec.getPrsMx()).isEqualByComparingTo("85.00");
        assertThat(rec.getOprId()).isEqualTo("TANAK ");
        assertThat(rec.getClCd()).isEqualTo("03");
    }

    @Test
    void everySampleRecordHasPlausibleValues() throws IOException {
        for (String line : sampleLines()) {
            LotRecord rec = parse(line);

            assertThat(rec.getQtyRj()).isLessThanOrEqualTo(rec.getQtyPrd());
            assertThat(rec.getQtyRwk()).isLessThanOrEqualTo(rec.getQtyPrd());
            assertThat(rec.getTmpMx()).isBetween(new BigDecimal("100.0"), new BigDecimal("300.0"));
            assertThat(rec.getTmpMn()).isBetween(new BigDecimal("100.0"), new BigDecimal("300.0"));
            assertThat(rec.getHumPct()).isBetween(BigDecimal.ZERO, new BigDecimal("100.0"));
            assertThat(rec.getPrsMx()).isBetween(BigDecimal.ZERO, new BigDecimal("2000.00"));
            assertThat(rec.getYmd()).matches("\\d{8}");
            assertThat(rec.getClCd()).matches("\\d{2}");
        }
    }

    @Test
    void writesBackEveryColumnUnchangedAndPadsTo80Bytes() throws IOException {
        for (String line : sampleLines()) {
            LotRecordLayout layout = LotRecordLayout.forRecordLength(line.length());

            String written = layout.format(layout.parse(line));

            assertThat(written).hasSize(LotRecordLayout.OUTPUT_LENGTH);
            assertThat(written).startsWith(line);
            assertThat(written.substring(line.length())).isBlank();
        }
    }

    @Test
    void writesHoldAsItsLeadingByteOnly() throws IOException {
        String line = sampleLines().get(0);
        LotRecordLayout layout = LotRecordLayout.forRecordLength(line.length());
        LotRecord rec = layout.parse(line);
        rec.setRank(LotRecord.RANK_HOLD);
        rec.setInspFlg("Y");

        String written = layout.format(rec);

        assertThat(written).hasSize(LotRecordLayout.OUTPUT_LENGTH);
        int rankPos = line.length() - 18;
        assertThat(written.charAt(rankPos)).isEqualTo('H');
        assertThat(written.charAt(rankPos - 1)).isEqualTo('Y');
    }

    @Test
    void appliesTheImpliedDecimalPointAndOverpunchSign() {
        assertThat(CobolNumber.parse("2180", 1)).isEqualByComparingTo("218.0");
        assertThat(CobolNumber.parse("12000", 2)).isEqualByComparingTo("120.00");
        assertThat(CobolNumber.parse("018M", 1)).isEqualByComparingTo("-18.4");
        assertThat(CobolNumber.parse("018D", 1)).isEqualByComparingTo("18.4");
        assertThat(CobolNumber.format(new BigDecimal("-18.4"), 4, 1)).isEqualTo("018M");
        assertThat(CobolNumber.format(new BigDecimal("218.0"), 4, 1)).isEqualTo("2180");
    }
}
