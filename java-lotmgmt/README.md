# java-lotmgmt

`cobol/LOTMGMT.cbl` (lot ranking batch, `jcl/RUNLOT.jcl` STEP010) ported to a Spring Boot 3 /
Spring Batch job. The COBOL sources, copybooks and sample data are untouched; this module reads
and writes the same flat files.

## Run

```
mvn package
java -jar target/java-lotmgmt-1.0.0-SNAPSHOT.jar
```

| property               | DDname   | default                          |
|------------------------|----------|----------------------------------|
| `lotmgmt.input-file`   | `LOTIN`  | `../data/lotmastr_daily.dat`     |
| `lotmgmt.output-file`  | `LOTOUT` | `../data/lotmastr_ranked.dat`    |
| `lotmgmt.error-file`   | `ERROUT` | `../data/lotmastr_errors.dat`    |

Records ranked `C` or `HOLD` are written to both the output and the error file, as in
`4000-WRITE`. The `A=n B=n C=n HOLD=n` totals of `0000-MAIN` are logged when the job ends.

## COBOL mapping

| COBOL                        | Java                                                |
|------------------------------|-----------------------------------------------------|
| `0000-MAIN` loop             | `BatchConfig#lotRankJob` / `lotRankStep` (chunk)     |
| `1000-READ`                  | `LotRecordLineMapper`                                |
| `2000-CALC`                  | `LotJudgeProcessor#calc`                             |
| `3000-JUDGE` .. `3300-…`     | `LotJudgeProcessor#judge`                            |
| `4000-WRITE`                 | `LotRecordWriter`, `RankCounters`                    |
| `WS-LOT-REC` (`LOTREC.cpy`)  | `LotRecord`, `LotRecordLayout`                       |

`WS-RJRATE` / `WS-RWRATE` are `BigDecimal` with `scale = 2` and `RoundingMode.HALF_UP`, which is
what `COMPUTE ... ROUNDED` into `PIC 9(03)V9(02)` does. `rank` is a `String` so `"HOLD"` stays
distinguishable from `"A"`/`"B"`/`"C"`; the fixed length record still gets only the leading byte
(`H`), exactly like `MOVE 'HOLD' TO LT-RANK PIC X(01)`.

## Record layout

`LotRecordLayout` holds the offsets used both for reading and for writing back, so no column can
shift. They were derived from the actual bytes of `data/lotmastr_daily.dat`, which do **not**
follow a naive packing of `copybooks/LOTREC.cpy`:

* a straight packing of the copybook is 79 bytes while the FD and the JCL use `LRECL=80`;
  the sample records are 73 bytes (the first one 70), so they are blank padded to 80 on output.
* the quantity fields are narrower than `PIC 9(07)`: reading them with the copybook widths makes
  `LT-QTYRJ` larger than `LT-QTYPRD` and turns the following fields into nonsense (humidity of
  506.5%, non numeric pressure). The widths that keep every sample value plausible are
  `LT-QTYPRD` 6, `LT-QTYRJ` 4 and `LT-QTYRWK` 5 digits.
* `LT-PRSMX` holds 5 digits instead of 6, still with two implied decimals (`12000` = `120.00`).
* everything from `LT-TMPMX` on is anchored on the end of the record. The first sample record is
  three bytes shorter than the others only because its rework quantity is not zero padded, so the
  layout derives the `LT-QTYRWK` width from the record length.
* there is one undocumented byte between `LT-RANK` and `LT-OPRID` (`1`, `2` or `3`, correlating
  with the operator). It is carried through unchanged.
* `LT-TMPMX` / `LT-TMPMN` are signed in the copybook but every sample value is unsigned; trailing
  overpunch signs are supported by `CobolNumber` anyway.
* `modern-wrapper/app.py` reads the rank at offset 70, which matches neither the copybook (62)
  nor the sample data (55, or 52 for the short record) — the wrapper and the batch output have
  drifted apart.

Sample data result: `A=1 B=0 C=5 HOLD=0` (no sample lot exceeds the 1250.00 press limit, so
`HOLD` is only covered by unit tests).
