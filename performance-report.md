# Performance Report

## Environment and method

- Windows 11, Java 17.0.12, Maven 3.9.16.
- CPU loop time is measured with `System.nanoTime()` inside `performCPUTask()`.
- I/O times are measured with `System.nanoTime()` across three application runs.
- Total application time is measured across three launches after packaging.

## Results

| Metric | Before optimization | After optimization |
|---|---:|---:|
| CPU task elapsed time | 24.17 ms average (7 runs) | Not changed; no CPU optimization applied |
| Memory use | Retains 1,000,000 record strings | Processes 1,000,000 records without retaining them |
| Heap measurement | Not captured numerically | Not captured numerically |
| I/O write time | 9.56 ms average (unbuffered) | 3.50 ms average (buffered) |
| Output file size | 158,894 bytes | 158,894 bytes |
| Total application time | No pre-optimization baseline recorded | 275.02 ms average (3 runs) |

The application reports the CPU result as `9999999900000000`. Both I/O methods write
10,000 records using the same line ending. In these runs, buffered writing reduced the
average measured write time by about 63%; timings may vary with JVM warmup, disk caching,
and system load.

## Bottlenecks and optimizations

- The 100-million-iteration loop is the CPU-intensive operation. Its elapsed time was
  measured, but this lab run did not capture a VisualVM CPU sample.
- Retaining all records in an `ArrayList` increases peak heap use because the list keeps
  references to every string until the method returns. The optimized loop does not retain
  the records.
- Writing records individually has higher measured elapsed time than using
  `BufferedWriter` in these runs.
- The project uses `long` for the order total to prevent the original `int` overflow.

VisualVM was installed, but no numeric heap profile was captured. The memory comparison
above is qualitative and should be supplemented with a VisualVM measurement for a
hardware-specific memory result.
