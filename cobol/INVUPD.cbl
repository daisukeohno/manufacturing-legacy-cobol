       IDENTIFICATION DIVISION.
       PROGRAM-ID. INVUPD.
       AUTHOR. K.SUZUKI.

       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT LOT-IN ASSIGN TO LOTIN
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT INV-OUT ASSIGN TO INVOUT
               ORGANIZATION IS LINE SEQUENTIAL.
           SELECT ALT-OUT ASSIGN TO ALTOUT
               ORGANIZATION IS LINE SEQUENTIAL.

       DATA DIVISION.
       FILE SECTION.
       FD  LOT-IN.
       01  LOT-IN-REC               PIC X(80).
       FD  INV-OUT.
       01  INV-OUT-REC              PIC X(80).
       FD  ALT-OUT.
       01  ALT-OUT-REC              PIC X(80).

       WORKING-STORAGE SECTION.
       COPY LOTREC.

       01  WS-FLAGS.
           05  WS-EOF               PIC X(01) VALUE 'N'.

       01  WS-INV.
           05  WS-SAFESTK           PIC 9(07) VALUE 5000.
           05  WS-ALCPCT            PIC 9(03)V9(01).
           05  WS-ALCQTY            PIC 9(07).

       PROCEDURE DIVISION.
       0000-MAIN.
           OPEN INPUT LOT-IN
           OPEN OUTPUT INV-OUT
           OPEN OUTPUT ALT-OUT

           PERFORM 1000-READ

           PERFORM UNTIL WS-EOF = 'Y'
               PERFORM 2000-ALLOC
               PERFORM 1000-READ
           END-PERFORM

           CLOSE LOT-IN
           CLOSE INV-OUT
           CLOSE ALT-OUT
           STOP RUN.

       1000-READ.
           READ LOT-IN INTO WS-LOT-REC
               AT END
                   MOVE 'Y' TO WS-EOF
           END-READ.

       2000-ALLOC.
           EVALUATE LT-RANK
               WHEN 'A'
                   MOVE 100.0 TO WS-ALCPCT
               WHEN 'B'
                   IF LT-SHFTCD = '3'
                       MOVE 70.0 TO WS-ALCPCT
                   ELSE
                       MOVE 85.0 TO WS-ALCPCT
                   END-IF
               WHEN 'C'
                   MOVE 0.0 TO WS-ALCPCT
                   WRITE ALT-OUT-REC FROM WS-LOT-REC
               WHEN OTHER
                   MOVE 0.0 TO WS-ALCPCT
                   WRITE ALT-OUT-REC FROM WS-LOT-REC
           END-EVALUATE

           COMPUTE WS-ALCQTY ROUNDED =
               (LT-QTYPRD - LT-QTYRJ) * WS-ALCPCT / 100

           IF WS-ALCQTY < WS-SAFESTK AND LT-RANK = 'A'
               MOVE 100.0 TO WS-ALCPCT
               COMPUTE WS-ALCQTY = LT-QTYPRD - LT-QTYRJ
           END-IF

           WRITE INV-OUT-REC FROM WS-LOT-REC.
