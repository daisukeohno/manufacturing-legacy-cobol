       01  WS-LOT-REC.
           05  LT-LOTNO            PIC X(10).
           05  LT-PRODCD           PIC X(08).
           05  LT-LINECD           PIC X(03).
           05  LT-SHFTCD           PIC X(01).
           05  LT-QTYPRD           PIC 9(07).
           05  LT-QTYRJ            PIC 9(07).
           05  LT-QTYRWK           PIC 9(07).
           05  LT-TMPMX            PIC S9(03)V9(01).
           05  LT-TMPMN            PIC S9(03)V9(01).
           05  LT-HUMPCT           PIC 9(03)V9(01).
           05  LT-PRSMX            PIC 9(04)V9(02).
           05  LT-INSPFLG          PIC X(01).
               88  LT-INSP-NG      VALUE 'N'.
               88  LT-INSP-OK      VALUE 'Y'.
               88  LT-INSP-PEND    VALUE ' '.
           05  LT-RANK             PIC X(01).
           05  LT-OPRID            PIC X(06).
           05  LT-YMD              PIC 9(08).
           05  LT-CLCD             PIC X(02).
