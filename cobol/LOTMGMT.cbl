       IDENTIFICATION DIVISION.
       PROGRAM-ID. LOTMGMT.
       AUTHOR. K.SUZUKI.

       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT LOT-IN ASSIGN TO LOTIN
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT LOT-OUT ASSIGN TO LOTOUT
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT ERR-OUT ASSIGN TO ERROUT
               ORGANIZATION IS LINE SEQUENTIAL.

       DATA DIVISION.
       FILE SECTION.
       FD  LOT-IN.
       01  LOT-IN-REC              PIC X(80).
       FD  LOT-OUT.
       01  LOT-OUT-REC             PIC X(80).
       FD  ERR-OUT.
       01  ERR-OUT-REC             PIC X(80).

       WORKING-STORAGE SECTION.
       COPY LOTREC.

       01  WS-FLAGS.
           05  WS-EOF              PIC X(01) VALUE 'N'.
           05  WS-RC               PIC 9(02) VALUE ZERO.

       01  WS-CALC.
           05  WS-RJRATE           PIC 9(03)V9(02).
           05  WS-RWRATE           PIC 9(03)V9(02).
           05  WS-NETQTY           PIC 9(07).

       01  WS-CNT.
           05  WS-CNT-A            PIC 9(05) VALUE ZERO.
           05  WS-CNT-B            PIC 9(05) VALUE ZERO.
           05  WS-CNT-C            PIC 9(05) VALUE ZERO.
           05  WS-CNT-HOLD         PIC 9(05) VALUE ZERO.

       PROCEDURE DIVISION.
       0000-MAIN.
           OPEN INPUT LOT-IN
           OPEN OUTPUT LOT-OUT
           OPEN OUTPUT ERR-OUT

           PERFORM 1000-READ

           PERFORM UNTIL WS-EOF = 'Y'
               PERFORM 2000-CALC
               PERFORM 3000-JUDGE
               PERFORM 4000-WRITE
               PERFORM 1000-READ
           END-PERFORM

           CLOSE LOT-IN
           CLOSE LOT-OUT
           CLOSE ERR-OUT

           DISPLAY 'A=' WS-CNT-A ' B=' WS-CNT-B
                   ' C=' WS-CNT-C ' HOLD=' WS-CNT-HOLD
           STOP RUN.

       1000-READ.
           READ LOT-IN INTO WS-LOT-REC
               AT END
                   MOVE 'Y' TO WS-EOF
           END-READ.

       2000-CALC.
           IF LT-QTYPRD = ZERO
               MOVE 0 TO WS-RJRATE
               MOVE 0 TO WS-RWRATE
               GO TO 2000-EXIT
           END-IF

           COMPUTE WS-RJRATE ROUNDED =
               (LT-QTYRJ * 100) / LT-QTYPRD

           COMPUTE WS-RWRATE ROUNDED =
               (LT-QTYRWK * 100) / LT-QTYPRD

           COMPUTE WS-NETQTY =
               LT-QTYPRD - LT-QTYRJ - LT-QTYRWK.

       2000-EXIT.
           EXIT.

       3000-JUDGE.
           IF LT-CLCD = '01'
               PERFORM 3100-JUDGE-INJ
           ELSE
           IF LT-CLCD = '02'
               PERFORM 3200-JUDGE-PRS
           ELSE
               PERFORM 3300-JUDGE-DFLT
           END-IF
           END-IF.

       3100-JUDGE-INJ.
           IF LT-TMPMX > 215.5
               MOVE 'C' TO LT-RANK
               GO TO 3100-EXIT
           END-IF

           IF LT-TMPMN < 180.0
               MOVE 'C' TO LT-RANK
               GO TO 3100-EXIT
           END-IF

           IF WS-RJRATE > 8.00
               MOVE 'C' TO LT-RANK
           ELSE
           IF WS-RJRATE > 3.00
               MOVE 'B' TO LT-RANK
           ELSE
           IF LT-HUMPCT > 65.0 AND WS-RJRATE > 1.50
               MOVE 'B' TO LT-RANK
           ELSE
               MOVE 'A' TO LT-RANK
           END-IF
           END-IF
           END-IF.

       3100-EXIT.
           EXIT.

       3200-JUDGE-PRS.
           IF LT-PRSMX > 1250.00
               MOVE 'HOLD' TO LT-RANK
               MOVE 'Y' TO LT-INSPFLG
               GO TO 3200-EXIT
           END-IF

           IF WS-RJRATE > 5.00
               MOVE 'C' TO LT-RANK
           ELSE
           IF WS-RJRATE > 2.00
               MOVE 'B' TO LT-RANK
           ELSE
               MOVE 'A' TO LT-RANK
           END-IF
           END-IF.

       3200-EXIT.
           EXIT.

       3300-JUDGE-DFLT.
           IF WS-RJRATE > 10.00
               MOVE 'C' TO LT-RANK
           ELSE
           IF WS-RJRATE > 4.00
               MOVE 'B' TO LT-RANK
           ELSE
               MOVE 'A' TO LT-RANK
           END-IF
           END-IF.

       4000-WRITE.
           EVALUATE LT-RANK
               WHEN 'A'
                   ADD 1 TO WS-CNT-A
               WHEN 'B'
                   ADD 1 TO WS-CNT-B
               WHEN 'C'
                   ADD 1 TO WS-CNT-C
                   WRITE ERR-OUT-REC FROM WS-LOT-REC
               WHEN OTHER
                   ADD 1 TO WS-CNT-HOLD
                   WRITE ERR-OUT-REC FROM WS-LOT-REC
           END-EVALUATE

           WRITE LOT-OUT-REC FROM WS-LOT-REC.
