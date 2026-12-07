# SE423 Lab Report: Build Automation, CI/CD and Performance Profiling

## 1. Objective

This lab configures a Java 17 Maven project, tests and builds it with JUnit, adds a
GitHub Actions CI pipeline, and compares CPU, memory, and file-I/O behavior before
and after selected optimizations.

## 2. Environment

| Component | Version or platform |
|---|---|
| Operating system | Windows 11 |
| Java | JDK 17.0.12 |
| Maven | 3.9.16 |
| Unit testing | JUnit 4.13.2 |
| Memory/CPU profiling tools | JDK Flight Recorder (JFR); VisualVM 2.2.1 installed |
| CI runner | GitHub Actions, `ubuntu-latest` |

Project coordinates: `com.lab.performance:performance-lab:1.0-SNAPSHOT`.

Repository: [Hussnain14725/performance_lab](https://github.com/Hussnain14725/performance_lab).

Implementation: [App.java](src/main/java/com/lab/performance/App.java),
[AppTest.java](src/test/java/com/lab/performance/AppTest.java), and
[maven-ci.yml](.github/workflows/maven-ci.yml).

## 3. Implementation and test results

The application generates 100,000 order IDs and totals them using `long`. The original
`int` implementation overflowed; the corrected result is `5,000,050,000`.

Four JUnit tests cover normal totals, empty input, duplicates, and a large total that
would overflow a 32-bit integer. `mvn clean package` passed locally and in GitHub Actions.

The CI workflow runs Maven compile, tests, and packaging on pushes and pull requests to
`main`. A deliberate compilation error was pushed to verify that the build fails and
later steps are skipped. The error was corrected, and the workflow passed again.

- [Successful CI run with build and performance-check](https://github.com/Hussnain14725/performance_lab/actions/runs/47760801877)
- [Intentional CI failure](https://github.com/Hussnain14725/performance_lab/actions/runs/47757258269)
- [Corrected build run](https://github.com/Hussnain14725/performance_lab/actions/runs/47757352862)

The additional `performance-check` job declares `needs: build`. The successful run
confirms it started after `build` completed successfully and then built and executed
the application.

## 4. Performance results

| Metric | Before optimization | After optimization |
|---|---:|---:|
| CPU task elapsed time | 24.17 ms average over 7 runs | No CPU optimization applied |
| Memory behavior | Retains 1,000,000 record strings in a list | Processes 1,000,000 records without retaining the list |
| Heap usage | JFR recorded up to 146.0 MB before GC in one whole-application run | No separate optimized-only heap measurement |
| I/O write time | 9.56 ms average, unbuffered (3 runs) | 3.50 ms average, buffered (3 runs) |
| I/O output size | 158,894 bytes | 158,894 bytes |
| Total application time | No pre-optimization baseline recorded | 275.02 ms average over 3 launches |

The CPU method produced `9999999900000000`. In the I/O runs, both methods wrote 10,000
records with the same line ending and equal file sizes. Buffered writing was about 63%
faster on average in these trials. This is a local measurement, not a guarantee of
improvement on other machines or workloads.

### Profiling observations

The short JFR recording contains four execution samples; two sampled
`performCPUTask()`. The GC summaries recorded heap use up to 146.0 MB before GC and
117.9 MB after the final recorded GC, with 252 MB committed. JFR also recorded three
allocation samples attributed to `performMemoryTask()`, with an estimated sample weight
of approximately 20.28 MiB. Sample weight is not the same as retained heap size or total
allocated memory.

These are whole-application observations from one short recording, not an isolated
before/after heap benchmark. The optimized memory method was not separately profiled.
VisualVM was installed, but no VisualVM CPU/heap screenshot was captured. The JFR file is
available locally at `target/performance-lab.jfr`; it is git-ignored because it contains
machine-specific profiling metadata.

## 5. Bottlenecks and optimizations

1. **CPU:** The 100-million-iteration loop is the CPU-intensive method. Its elapsed time
   was measured, but this lab did not apply a CPU optimization.
2. **Memory:** Retaining one million strings in an `ArrayList` increases peak heap use.
   The optimized loop processes records without retaining them. A numeric, isolated
   before/after heap comparison remains to be captured.
3. **I/O:** Individual writes took longer than buffered writes in the measured runs.
   `BufferedWriter` reduces calls passed to the underlying writer; actual speed depends
   on JVM buffering, filesystem behavior, and system load.
4. **Correctness:** Changing the total from `int` to `long` prevents overflow for the
   100,000-order example.

## 6. Reproduction

From the project directory:

```powershell
mvn clean package
java -cp target\classes com.lab.performance.App
```

The application writes `orders.txt` and `orders_optimized.txt` in the working directory.
Both generated files are excluded from Git.

## 7. Conclusion and remaining evidence

The Maven build, four unit tests, normal CI pipeline, intentional CI failure test, and
dependent application-execution check all passed in their expected states. The measured
buffered I/O implementation was faster in these trials and produced the same output size.
The memory optimization avoids retaining the full collection, but a separate
VisualVM/JFR before-and-after heap capture is still needed for a numeric comparison.

The Actions links above can be used to capture the required success, failure, and
corrected-run screenshots for submission. A VisualVM profiling screenshot is not
included in this report.
