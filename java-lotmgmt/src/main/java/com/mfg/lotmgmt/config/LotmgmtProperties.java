package com.mfg.lotmgmt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** File assignments of the COBOL program: LOTIN, LOTOUT and ERROUT. */
@ConfigurationProperties(prefix = "lotmgmt")
public class LotmgmtProperties {

    private String inputFile = "data/lotmastr_daily.dat";
    private String outputFile = "data/lotmastr_ranked.dat";
    private String errorFile = "data/lotmastr_errors.dat";
    private int chunkSize = 10;

    public String getInputFile() {
        return inputFile;
    }

    public void setInputFile(String inputFile) {
        this.inputFile = inputFile;
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public String getErrorFile() {
        return errorFile;
    }

    public void setErrorFile(String errorFile) {
        this.errorFile = errorFile;
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }
}
