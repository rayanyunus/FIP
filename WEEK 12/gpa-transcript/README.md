# GPA & Transcript Draft Generator

A Java 11+ command-line app (works on 11, 17 and later) that imports course results from CSV, computes GPA/CGPA using a
configurable grading scale, prints per-semester summaries, and exports a plain-text transcript draft.
Includes a rule-based **Progress Coach** ("what do I need next term to reach a 4.0 CGPA?").

No runtime dependencies. JUnit 5 is used for tests only.

## Run

With Maven:

```bash
mvn test                      # run the unit tests
mvn package                   # build target/gpa-transcript-1.0.0.jar
java -jar target/gpa-transcript-1.0.0.jar
```

Without Maven (plain JDK):

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out gpa.cli.WizardApp
```

Run it from the project root so the default path `data/sample_results.csv` resolves.

## CSV format

```
semester,code,title,units,grade
Year 1 - Semester 1,CSC101,Introduction to Computing,3,A
```

- Header row is optional. Blank lines and lines starting with `#` are ignored.
- Titles containing commas must be quoted: `"Discrete Math, Logic"`.
- Grade symbols are case-insensitive.

## Grading scale JSON

```json
{
  "name": "5.0 Scale",
  "max": 5.0,
  "grades": { "A": 5.0, "B": 4.0, "C": 3.0, "D": 2.0, "E": 1.0, "F": 0.0 },
  "excluded": ["W", "I", "IP"]
}
```

`excluded` symbols are valid but do not count toward units or GPA. Samples: `data/scale_5.json`, `data/scale_4.json`.
If you press Enter at the scale prompt, the built-in 5.0 scale is used.

## Validation and error handling

Bad rows are skipped and reported with their line number; the wizard asks whether to continue with the valid rows.

| Problem | Behaviour |
|---|---|
| Invalid grade symbol (e.g. `Z`) | Row rejected, reported |
| Missing credit units | Row rejected, reported |
| Non-numeric or non-positive units | Row rejected, reported |
| Too few columns | Row rejected, reported |
| Unreadable file / bad scale JSON | Error shown, prompt again |

Try it with `data/sample_with_errors.csv`.

## Formulas

- Quality points = units x grade points
- GPA = sum(quality points) / sum(units), per semester
- CGPA = cumulative quality points / cumulative units
- Coach: required next-term GPA = (target x (units + nextUnits) - currentPoints) / nextUnits.
  If it exceeds the scale maximum, the target is reported as unreachable.

## Project layout

```
src/main/java/gpa/
  model/    Course, SemesterSummary, GradeScale
  io/       CsvReader, ScaleLoader, TranscriptWriter
  service/  GpaCalculator, ProgressCoach
  cli/      WizardApp (main)
src/test/java/gpa/   GpaCalculatorTest, CsvReaderTest, ProgressCoachTest, ScaleLoaderTest
data/                sample CSVs and scale JSON files
```

## Design notes

- Records for immutable data; calculation, I/O and CLI are separate so the math is testable without I/O.
- Errors are collected, not thrown, during import so one bad row doesn't hide the others.
- The scale JSON is parsed with a small regex-based loader to avoid third-party dependencies.
  Swap in Jackson or Gson if you need nested or more complex config.
- Written to Java 11 syntax (plain classes instead of records, classic `switch`) so it runs on older JDKs and newer ones alike.
- PDF export is intentionally left out; the transcript is TXT.
