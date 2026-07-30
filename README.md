# mfg-lot-system

Lot management / QC / inventory batch jobs.

Ported from AS/400 circa 2003. Ask Suzuki-san if something breaks.

## Run

See jcl/. modern-wrapper/ is a REST bridge someone added around 2016, not sure who.

## Folders

- cobol/ - programs
- copybooks/ - copybooks
- jcl/ - batch job cards
- data/ - sample files
- modern-wrapper/ - Flask API on top of the batch output files
