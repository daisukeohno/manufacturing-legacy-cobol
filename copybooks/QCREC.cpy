       01  WS-QC-REC.
           05  QC-LOTNO            PIC X(10).
           05  QC-ITEMCD           PIC X(04).
           05  QC-MSRVAL           PIC S9(05)V9(03).
           05  QC-UPRLIM           PIC S9(05)V9(03).
           05  QC-LWRLIM           PIC S9(05)V9(03).
           05  QC-JDGCD            PIC X(01).
               88  QC-JDG-PASS     VALUE '1'.
               88  QC-JDG-FAIL     VALUE '2'.
               88  QC-JDG-RETEST   VALUE '3'.
           05  QC-RETCT            PIC 9(01).
           05  QC-INSID            PIC X(06).
