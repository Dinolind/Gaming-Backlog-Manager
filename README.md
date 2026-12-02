# Archivist

A Java Swing gaming backlog manager built for the Data Structure Design Project. Archivist uses a student-written binary search tree for the active backlog and a student-written sorted-array priority queue for personalized recommendations.

## Features

- Browse and search a preloaded catalog of 250 unique games.
- Add and remove games from the backlog and filter by rating.
- Generate up to five recommendations based on rating, completion time, difficulty and genre.
- Mark games completed, record dates and notes, and remove completion records.
- Automatically save and restore the backlog and completion history.

## Requirements

- JDK 21 (Java and javac available on PATH).
- A graphical desktop environment for Swing.
- Python 3 with numpy, pandas and matplotlib for reproducing plots (not required to run the application).
- No external Java libraries.

Run all commands from the extracted project root so relative data paths resolve correctly.

## Compile and run (Windows PowerShell)

```powershell
$files = Get-ChildItem -Path src,tests,benchmarks -Recurse -Filter *.java
javac -d out $files.FullName
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

On macOS/Linux (shell):

```sh
find src tests benchmarks -name '*.java' -print > sources.txt
javac -d out @sources.txt && java -cp out Main
```

## Using Archivist

1. In Catalog, select an available title and click Add to backlog.
2. In My Backlog, search or filter by rating; remove a game or mark it completed with optional notes.
3. In Recommendations, enter any combination of preferences and click Find recommendations. Blank preferences are ignored.
4. In History, view notes or remove a completion record. Removing a record makes the game available in the catalog again.
5. Close the application normally. Changes are automatically saved.

`data/games.csv` is required and contains 250 games. The original 60 entries and IDs were preserved when the catalog was expanded; new ratings, completion times and difficulty labels are illustrative estimates. The application generates `data/backlog.csv` and `data/completed.csv` as needed. To reset a collection, close the application, back up both personal files, then remove them. Do not delete games.csv. Personal save files should not be included in a clean submission.

## Automated tests

After compiling, run:

```powershell
java -cp out tests.ModelTest
java -cp out tests.BSTTest
java -cp out tests.PriorityQueueTest
java -cp out tests.BackendTest
java -cp out tests.StorageTest
```

StorageTest uses temporary files instead of the application's personal save files.

## Reproduce benchmarks and plots

The Java benchmarks overwrite their respective raw result CSVs. Preserve the submitted originals before rerunning if you want to compare machines or sessions.

```powershell
java -Xms512m -Xmx2g -cp out benchmarks.BSTBenchmark
java -Xms512m -Xmx2g -cp out benchmarks.PQBenchmark
python -m pip install numpy pandas matplotlib
python scripts/analyze.py
```

Expected output: 1,600 BST measurements and 1,400 PQ measurements (excluding headers), 12 primary plots, 11 fit plots, performance_summary.csv, curve_fits.csv, and candidate_fits.csv. Actual timings will vary by machine and run; fixed seeds reproduce workloads, not timings. See results/environment.txt for the recorded local benchmark environment.

## Project organization

```text
src/                   Java application source
  model/               Game and preference models
  structures/          Custom BST and priority queue
  service/             Catalog, backlog, recommendations, persistence
  ui/                  Swing interface and theme
  Main.java            Application entry point
tests/                 Automated correctness tests
benchmarks/            Java performance experiments
data/games.csv          Required 250-game catalog
scripts/analyze.py      Reproducible analysis
results/               Raw CSVs, environment, summaries and fits
  plots/               Performance and curve-fitting figures
docs/                  Design, performance and AI documentation
```

## Documentation

- [System and data structure design](docs/DESIGN.md)
- [Performance evaluation](docs/PERFORMANCE.md)
- [AI assistance disclosure](docs/AI_USAGE.md)

The custom data structure implementations are student-written. AI assistance was used for permitted peripheral tasks, including UI, testing, benchmarking, analysis, documentation, and debugging support. See the disclosure for details.
