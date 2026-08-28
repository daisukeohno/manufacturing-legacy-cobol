package com.mfg.lotmgmt.domain;

import java.math.BigDecimal;

/**
 * In-memory equivalent of the {@code WS-LOT-REC} record described by copybooks/LOTREC.cpy.
 *
 * <p>{@code rank} is kept as a {@code String} so that {@code "HOLD"} stays distinguishable from
 * {@code "A"}/{@code "B"}/{@code "C"}; the fixed length output still truncates it to one byte,
 * exactly like {@code MOVE 'HOLD' TO LT-RANK PIC X(01)} does in COBOL.
 */
public class LotRecord {

    public static final String RANK_A = "A";
    public static final String RANK_B = "B";
    public static final String RANK_C = "C";
    public static final String RANK_HOLD = "HOLD";

    private String lotNo;
    private String prodCd;
    private String lineCd;
    private String shftCd;
    private int qtyPrd;
    private int qtyRj;
    private int qtyRwk;
    private BigDecimal tmpMx;
    private BigDecimal tmpMn;
    private BigDecimal humPct;
    private BigDecimal prsMx;
    private String inspFlg;
    private String rank;
    /**
     * Single byte sitting between LT-RANK and LT-OPRID in data/lotmastr_daily.dat. It is not
     * described by the copybook (see LotRecordLayout) and is carried through untouched.
     */
    private String filler;
    private String oprId;
    private String ymd;
    private String clCd;

    /** WS-RJRATE, PIC 9(03)V9(02) ROUNDED. */
    private BigDecimal rjRate = BigDecimal.ZERO;
    /** WS-RWRATE, PIC 9(03)V9(02) ROUNDED. */
    private BigDecimal rwRate = BigDecimal.ZERO;
    /** WS-NETQTY, PIC 9(07). */
    private int netQty;

    /** Length of the input record, used to write the record back with the same column layout. */
    private int sourceLength;

    public String getLotNo() {
        return lotNo;
    }

    public void setLotNo(String lotNo) {
        this.lotNo = lotNo;
    }

    public String getProdCd() {
        return prodCd;
    }

    public void setProdCd(String prodCd) {
        this.prodCd = prodCd;
    }

    public String getLineCd() {
        return lineCd;
    }

    public void setLineCd(String lineCd) {
        this.lineCd = lineCd;
    }

    public String getShftCd() {
        return shftCd;
    }

    public void setShftCd(String shftCd) {
        this.shftCd = shftCd;
    }

    public int getQtyPrd() {
        return qtyPrd;
    }

    public void setQtyPrd(int qtyPrd) {
        this.qtyPrd = qtyPrd;
    }

    public int getQtyRj() {
        return qtyRj;
    }

    public void setQtyRj(int qtyRj) {
        this.qtyRj = qtyRj;
    }

    public int getQtyRwk() {
        return qtyRwk;
    }

    public void setQtyRwk(int qtyRwk) {
        this.qtyRwk = qtyRwk;
    }

    public BigDecimal getTmpMx() {
        return tmpMx;
    }

    public void setTmpMx(BigDecimal tmpMx) {
        this.tmpMx = tmpMx;
    }

    public BigDecimal getTmpMn() {
        return tmpMn;
    }

    public void setTmpMn(BigDecimal tmpMn) {
        this.tmpMn = tmpMn;
    }

    public BigDecimal getHumPct() {
        return humPct;
    }

    public void setHumPct(BigDecimal humPct) {
        this.humPct = humPct;
    }

    public BigDecimal getPrsMx() {
        return prsMx;
    }

    public void setPrsMx(BigDecimal prsMx) {
        this.prsMx = prsMx;
    }

    public String getInspFlg() {
        return inspFlg;
    }

    public void setInspFlg(String inspFlg) {
        this.inspFlg = inspFlg;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public String getFiller() {
        return filler;
    }

    public void setFiller(String filler) {
        this.filler = filler;
    }

    public String getOprId() {
        return oprId;
    }

    public void setOprId(String oprId) {
        this.oprId = oprId;
    }

    public String getYmd() {
        return ymd;
    }

    public void setYmd(String ymd) {
        this.ymd = ymd;
    }

    public String getClCd() {
        return clCd;
    }

    public void setClCd(String clCd) {
        this.clCd = clCd;
    }

    public BigDecimal getRjRate() {
        return rjRate;
    }

    public void setRjRate(BigDecimal rjRate) {
        this.rjRate = rjRate;
    }

    public BigDecimal getRwRate() {
        return rwRate;
    }

    public void setRwRate(BigDecimal rwRate) {
        this.rwRate = rwRate;
    }

    public int getNetQty() {
        return netQty;
    }

    public void setNetQty(int netQty) {
        this.netQty = netQty;
    }

    public int getSourceLength() {
        return sourceLength;
    }

    public void setSourceLength(int sourceLength) {
        this.sourceLength = sourceLength;
    }

    @Override
    public String toString() {
        return "LotRecord[" + lotNo + " clcd=" + clCd + " rank=" + rank + " rjRate=" + rjRate + "]";
    }
}
