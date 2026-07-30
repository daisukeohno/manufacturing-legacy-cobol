       IDENTIFICATION DIVISION.
       PROGRAM-ID. QCINSP.
       AUTHOR. K.SUZUKI.

       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT QC-IN ASSIGN TO QCIN
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT QC-OUT ASSIGN TO QCOUT
               ORGANIZATION IS LINE SEQUENTIAL.

       DATA DIVISION.
       FILE SECTION.
       FD  QC-IN.
       01  QC-IN-REC               PIC X(80).
       FD  QC-OUT.
       01  QC-OUT-REC              PIC X(80).

       WORKING-STORAGE SECTION.
       COPY QCREC.

       01  WS-FLAGS.
           05  WS-EOF              PIC X(01) VALUE 'N'.

       01  WS-TOL.
           05  WS-TOLPCT           PIC 9(02)V9(01) VALUE 12.5.
           05  WS-DELTA            PIC S9(05)V9(03).

       PROCEDURE DIVISION.
       0000-MAIN.
           OPEN INPUT QC-IN
           OPEN OUTPUT QC-OUT

           PERFORM 1000-READ

           PERFORM UNTIL WS-EOF = 'Y'
               PERFORM 2000-EVAL
               WRITE QC-OUT-REC FROM WS-QC-REC
               PERFORM 1000-READ
           END-PERFORM

           CLOSE QC-IN
           CLOSE QC-OUT
           STOP RUN.

       1000-READ.
           READ QC-IN INTO WS-QC-REC
               AT END
                   MOVE 'Y' TO WS-EOF
           END-READ.

       2000-EVAL.
           IF QC-MSRVAL > QC-UPRLIM OR QC-MSRVAL < QC-LWRLIM
               PERFORM 2100-OUT-OF-SPEC
           ELSE
               MOVE '1' TO QC-JDGCD
           END-IF.

       2100-OUT-OF-SPEC.
           COMPUTE WS-DELTA = QC-MSRVAL - QC-UPRLIM

           IF QC-MSRVAL < QC-LWRLIM
               COMPUTE WS-DELTA = QC-LWRLIM - QC-MSRVAL
           END-IF

           IF QC-ITEMCD = 'T001' OR QC-ITEMCD = 'T002'
               IF WS-DELTA <= 0.050 AND QC-RETCT < 2
                   MOVE '3' TO QC-JDGCD
                   ADD 1 TO QC-RETCT
               ELSE
                   MOVE '2' TO QC-JDGCD
               END-IF
           ELSE
           IF QC-ITEMCD = 'P010'
               IF WS-DELTA <= 2.000 AND QC-RETCT = 0
                   MOVE '3' TO QC-JDGCD
                   ADD 1 TO QC-RETCT
               ELSE
                   MOVE '2' TO QC-JDGCD
               END-IF
           ELSE
               MOVE '2' TO QC-JDGCD
           END-IF
           END-IF.
