package com.mfg.lotmgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Spring Batch port of cobol/LOTMGMT.cbl (jcl/RUNLOT.jcl STEP010). */
@SpringBootApplication
public class LotmgmtApplication {

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(LotmgmtApplication.class, args)));
    }
}
