package com.mfg.lotmgmt.domain;

/**
 * Byte offsets of a lot master record, shared by the reader and the writer so that a record can
 * be rebuilt without shifting any column.
 *
 * <p>The offsets were derived from data/lotmastr_daily.dat rather than from a naive packing of
 * copybooks/LOTREC.cpy, because the sample data does not use the copybook widths:
 *
 * <pre>
 *   offset  width  field       copybook        sample data
 *   0       10     LT-LOTNO    X(10)           same
 *   10       8     LT-PRODCD   X(08)           same
 *   18       3     LT-LINECD   X(03)           same
 *   21       1     LT-SHFTCD   X(01)           same (always '0' in the sample)
 *   22       6     LT-QTYPRD   9(07)           6 digits
 *   28       4     LT-QTYRJ    9(07)           4 digits
 *   32       n     LT-QTYRWK   9(07)           5 digits (2 on the first, short, record)
 *   +0       4     LT-TMPMX    S9(03)V9(01)    same, unsigned in the sample
 *   +4       4     LT-TMPMN    S9(03)V9(01)    same, unsigned in the sample
 *   +8       4     LT-HUMPCT   9(03)V9(01)     same
 *   +12      5     LT-PRSMX    9(04)V9(02)     5 digits, still scale 2 (e.g. 12000 = 120.00)
 *   +17      1     LT-INSPFLG  X(01)           same (' ' = LT-INSP-PEND)
 *   +18      1     LT-RANK     X(01)           same ('0' placeholder before ranking)
 *   +19      1     -           -               undocumented byte, correlates with the operator
 *   +20      6     LT-OPRID    X(06)           same
 *   +26      8     LT-YMD      9(08)           same
 *   +34      2     LT-CLCD     X(02)           same
 * </pre>
 *
 * <p>Everything from LT-TMPMX onwards is anchored on the end of the record ({@code TAIL_WIDTH}
 * bytes), which is why only the LT-QTYRWK width varies: five of the six sample records are 73
 * bytes, the first one is 70 bytes because its rework quantity is not zero padded. Reading the
 * quantities with the copybook widths instead would make LT-QTYRJ exceed LT-QTYPRD and turn the
 * temperature/pressure fields into nonsense (e.g. a humidity of 506.5%), so the copybook widths
 * were rejected for the quantity and pressure fields.
 *
 * <p>Records are written back padded with blanks to {@value #OUTPUT_LENGTH} bytes, the LRECL of
 * the FD and of jcl/RUNLOT.jcl.
 */
public final class LotRecordLayout {

    public static final int OUTPUT_LENGTH = 80;

    /** LT-LOTNO .. LT-SHFTCD, i.e. everything before the quantities. */
    private static final int HEAD_WIDTH = 22;
    /** LT-TMPMX .. LT-CLCD, i.e. everything after the quantities. */
    private static final int TAIL_WIDTH = 36;

    private static final int LOTNO_POS = 0;
    private static final int LOTNO_LEN = 10;
    private static final int PRODCD_POS = 10;
    private static final int PRODCD_LEN = 8;
    private static final int LINECD_POS = 18;
    private static final int LINECD_LEN = 3;
    private static final int SHFTCD_POS = 21;
    private static final int SHFTCD_LEN = 1;
    private static final int QTYPRD_POS = 22;
    private static final int QTYPRD_LEN = 6;
    private static final int QTYRJ_POS = 28;
    private static final int QTYRJ_LEN = 4;
    private static final int QTYRWK_POS = 32;

    private static final int TMPMX_OFF = 0;
    private static final int TMPMX_LEN = 4;
    private static final int TMPMN_OFF = 4;
    private static final int TMPMN_LEN = 4;
    private static final int HUMPCT_OFF = 8;
    private static final int HUMPCT_LEN = 4;
    private static final int PRSMX_OFF = 12;
    private static final int PRSMX_LEN = 5;
    private static final int INSPFLG_OFF = 17;
    private static final int RANK_OFF = 18;
    private static final int FILLER_OFF = 19;
    private static final int OPRID_OFF = 20;
    private static final int OPRID_LEN = 6;
    private static final int YMD_OFF = 26;
    private static final int YMD_LEN = 8;
    private static final int CLCD_OFF = 34;
    private static final int CLCD_LEN = 2;

    private static final int TMP_SCALE = 1;
    private static final int HUMPCT_SCALE = 1;
    private static final int PRSMX_SCALE = 2;

    /** Width of LT-QTYRWK, the only field whose width follows the record length. */
    private final int qtyRwkLen;

    private LotRecordLayout(int qtyRwkLen) {
        this.qtyRwkLen = qtyRwkLen;
    }

    public static LotRecordLayout forRecordLength(int recordLength) {
        int qtyRwkLen = recordLength - HEAD_WIDTH - TAIL_WIDTH - QTYPRD_LEN - QTYRJ_LEN;
        if (qtyRwkLen < 1) {
            throw new IllegalArgumentException("record too short to hold a lot record: " + recordLength);
        }
        return new LotRecordLayout(qtyRwkLen);
    }

    public int recordLength() {
        return HEAD_WIDTH + QTYPRD_LEN + QTYRJ_LEN + qtyRwkLen + TAIL_WIDTH;
    }

    private int tailPos() {
        return QTYRWK_POS + qtyRwkLen;
    }

    public LotRecord parse(String line) {
        String record = line;
        if (record.length() < recordLength()) {
            throw new IllegalArgumentException("record shorter than its layout: " + record.length());
        }
        int tail = tailPos();
        LotRecord rec = new LotRecord();
        rec.setSourceLength(recordLength());
        rec.setLotNo(field(record, LOTNO_POS, LOTNO_LEN));
        rec.setProdCd(field(record, PRODCD_POS, PRODCD_LEN));
        rec.setLineCd(field(record, LINECD_POS, LINECD_LEN));
        rec.setShftCd(field(record, SHFTCD_POS, SHFTCD_LEN));
        rec.setQtyPrd(CobolNumber.parseInt(field(record, QTYPRD_POS, QTYPRD_LEN)));
        rec.setQtyRj(CobolNumber.parseInt(field(record, QTYRJ_POS, QTYRJ_LEN)));
        rec.setQtyRwk(CobolNumber.parseInt(field(record, QTYRWK_POS, qtyRwkLen)));
        rec.setTmpMx(CobolNumber.parse(field(record, tail + TMPMX_OFF, TMPMX_LEN), TMP_SCALE));
        rec.setTmpMn(CobolNumber.parse(field(record, tail + TMPMN_OFF, TMPMN_LEN), TMP_SCALE));
        rec.setHumPct(CobolNumber.parse(field(record, tail + HUMPCT_OFF, HUMPCT_LEN), HUMPCT_SCALE));
        rec.setPrsMx(CobolNumber.parse(field(record, tail + PRSMX_OFF, PRSMX_LEN), PRSMX_SCALE));
        rec.setInspFlg(field(record, tail + INSPFLG_OFF, 1));
        rec.setRank(field(record, tail + RANK_OFF, 1));
        rec.setFiller(field(record, tail + FILLER_OFF, 1));
        rec.setOprId(field(record, tail + OPRID_OFF, OPRID_LEN));
        rec.setYmd(field(record, tail + YMD_OFF, YMD_LEN));
        rec.setClCd(field(record, tail + CLCD_OFF, CLCD_LEN));
        return rec;
    }

    /** Rebuilds the record and pads it with blanks to the 80 byte LRECL. */
    public String format(LotRecord rec) {
        StringBuilder sb = new StringBuilder();
        sb.append(alphanumeric(rec.getLotNo(), LOTNO_LEN));
        sb.append(alphanumeric(rec.getProdCd(), PRODCD_LEN));
        sb.append(alphanumeric(rec.getLineCd(), LINECD_LEN));
        sb.append(alphanumeric(rec.getShftCd(), SHFTCD_LEN));
        sb.append(CobolNumber.formatInt(rec.getQtyPrd(), QTYPRD_LEN));
        sb.append(CobolNumber.formatInt(rec.getQtyRj(), QTYRJ_LEN));
        sb.append(CobolNumber.formatInt(rec.getQtyRwk(), qtyRwkLen));
        sb.append(CobolNumber.format(rec.getTmpMx(), TMPMX_LEN, TMP_SCALE));
        sb.append(CobolNumber.format(rec.getTmpMn(), TMPMN_LEN, TMP_SCALE));
        sb.append(CobolNumber.format(rec.getHumPct(), HUMPCT_LEN, HUMPCT_SCALE));
        sb.append(CobolNumber.format(rec.getPrsMx(), PRSMX_LEN, PRSMX_SCALE));
        sb.append(alphanumeric(rec.getInspFlg(), 1));
        sb.append(rankByte(rec.getRank()));
        sb.append(alphanumeric(rec.getFiller(), 1));
        sb.append(alphanumeric(rec.getOprId(), OPRID_LEN));
        sb.append(alphanumeric(rec.getYmd(), YMD_LEN));
        sb.append(alphanumeric(rec.getClCd(), CLCD_LEN));
        return alphanumeric(sb.toString(), OUTPUT_LENGTH);
    }

    /** MOVE 'HOLD' TO LT-RANK keeps only the leading byte of a PIC X(01) item. */
    private static String rankByte(String rank) {
        return alphanumeric(rank, 1);
    }

    private static String field(String record, int pos, int len) {
        return record.substring(pos, pos + len);
    }

    private static String alphanumeric(String value, int len) {
        String text = value == null ? "" : value;
        if (text.length() >= len) {
            return text.substring(0, len);
        }
        return text + " ".repeat(len - text.length());
    }
}
