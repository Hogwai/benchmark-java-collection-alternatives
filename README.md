# benchmark-java-collection-alternatives

## Table of Contents

- [Description](#description)
- [Environment](#environment)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running the Benchmarks](#running-the-benchmarks)
- [Results](#results)
  - [fastutil](#fastutil)
    - [HashSet vs IntOpenHashSet](#hashset-vs-intopenhashset)
    - [ArrayList vs IntArrayList](#arraylist-vs-intarraylist)
    - [HashMap vs Int2IntOpenHashMap](#hashmap-vs-int2intopenhashmap)
  - [agrona](#agrona)
    - [ArrayList vs Agrona IntArrayList](#arraylist-vs-agrona-intarraylist)
    - [HashMap vs Agrona Int2IntHashMap](#hashmap-vs-agrona-int2inthashmap)
    - [HashSet vs Agrona IntHashSet](#hashset-vs-agrona-inthashset)
  - [eclipse-collections](#eclipse-collections)
    - [HashSet vs Eclipse IntHashSet](#hashset-vs-eclipse-inthashset)
    - [ArrayList vs Eclipse IntArrayList](#arraylist-vs-eclipse-intarraylist)
    - [HashMap vs MutableIntIntMap](#hashmap-vs-mutableintintmap)
  - [HPPC](#hppc)
    - [HashMap vs IntIntMap](#hashmap-vs-intintmap)
    - [ArrayList vs HPPC IntArrayList](#arraylist-vs-hppc-intarraylist)
    - [HashSet vs HPPC IntHashSet](#hashset-vs-hppc-inthashset)

---

## Description

This repository contains JMH (Java Microbenchmark Harness) benchmarks comparing the performance of standard Java collections from `java.util` with their optimized equivalents ([fastutil](https://github.com/vigna/fastutil), [agrona](https://github.com/aeron-io/agrona), [eclipse-collections](https://github.com/eclipse-collections/eclipse-collections), [HPPC](https://github.com/carrotsearch/hppc)).

Operations benchmarked:

- **Sets**: `add`, `contains` (hit/miss), `remove`, `iterate`, `addAll`, `removeIf`, `clear`. For HPPC, `removeAll` is used as the equivalent of `removeIf`.
- **Lists**: `add`, `get`, `contains` (hit/miss), `indexOf` (hit/miss), `set`, insertions and deletions at the beginning and middle, `remove` at the end, `iterate`, `sort`, `clear`. Note that sorting does not exist for Agrona's `IntArrayList`.
- **Maps**: `put`, `get` (hit/miss), `containsKey` (hit/miss), `putExisting`, `putAll`, `remove`, `iterate` over keys, values and entries, `clear`.

Absent lookups (miss cases) use out-of-range values that are never present in the collections. List linear searches use at most 1,024 queries per invocation, spread over the entire range of values. The `sort` benchmarks use a deterministic Fisher–Yates permutation of the data, prepared outside the timed region so that both implementations sort the exact same input. Agrona collections are sized with a capacity of `ceil(size / 0.65)` to match their default 0.65 load factor.

## Environment

- **OS**: Linux (WSL2)
- **CPU**: AMD Ryzen 9 9950X3D
- **RAM**: 32GB
- **JDK**: 25
- **JMH**: 1.37

## Prerequisites

- Java 25
- Maven 3.6.3 or higher (or use the wrapper)

## Installation

- Clone the repository:

```bash
git clone https://github.com/Hogwai/benchmark-java-collection-alternatives.git
```

- Download the dependencies:

```bash
mvn clean install
```

## Running the Benchmarks

### Command Line

```bash
mvn clean package && java -jar target/benchmarks.jar
```

### IntelliJ

To run the benchmarks directly from IntelliJ, you need to install the [JMH Java Microbenchmark Harness](https://plugins.jetbrains.com/plugin/7529-jmh-java-microbenchmark-harness) plugin.

## Results

### fastutil

Times are in microseconds (µs/op), measured with JMH (2 warm-up iterations, 5 measurement iterations, 1 fork).

#### HashSet vs IntOpenHashSet

The tables below present the benchmark results comparing `java.util.HashSet<Integer>` and `it.unimi.dsi.fastutil.ints.IntOpenHashSet` for the `add`, `contains` (hit/miss), `remove`, `iterate`, `addAll`, `removeIf` and `clear` operations.

##### Operation `add`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.739 ± 0.444             | 0.197 ± 0.132                   | ~3.75x       |
| 1000    | 7.548 ± 5.546             | 1.531 ± 1.189                   | ~4.93x       |
| 10,000  | 78.420 ± 113.146          | 19.077 ± 9.070                  | ~4.11x       |
| 100,000 | 2221.465 ± 1079.569       | 354.985 ± 167.659               | ~6.26x       |

##### Operation `contains (hit)`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.149 ± 0.069             | 0.129 ± 0.098                   | ~1.16x       |
| 1000    | 2.320 ± 1.344             | 0.740 ± 0.113                   | ~3.13x       |
| 10,000  | 26.025 ± 26.517           | 18.659 ± 15.329                 | ~1.39x       |
| 100,000 | 986.145 ± 2089.463        | 285.604 ± 40.328                | ~3.45x       |

##### Operation `contains (miss)`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.272 ± 0.372             | 0.138 ± 0.107                   | ~1.98x       |
| 1000    | 2.257 ± 2.756             | 1.392 ± 0.058                   | ~1.62x       |
| 10,000  | 21.454 ± 29.917           | 48.492 ± 14.964                 | ~0.44x       |
| 100,000 | 458.950 ± 1215.751        | 652.408 ± 112.427               | ~0.70x       |

##### Operation `remove`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.159 ± 0.023             | 0.212 ± 0.096                   | ~0.75x       |
| 1000    | 3.668 ± 2.607             | 1.749 ± 0.106                   | ~2.10x       |
| 10,000  | 36.210 ± 26.111           | 54.438 ± 7.571                  | ~0.67x       |
| 100,000 | 575.853 ± 578.551         | 643.026 ± 129.743               | ~0.90x       |

##### Operation `iterate`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.207 ± 0.063             | 0.076 ± 0.042                   | ~2.71x       |
| 1000    | 2.924 ± 0.294             | 0.441 ± 0.098                   | ~6.63x       |
| 10,000  | 29.981 ± 32.098           | 9.484 ± 3.738                   | ~3.16x       |
| 100,000 | 405.927 ± 116.425         | 586.900 ± 17.911                | ~0.69x       |

##### Operation `addAll`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.990 ± 0.452             | 0.298 ± 0.214                   | ~3.33x       |
| 1000    | 9.180 ± 6.128             | 2.339 ± 0.758                   | ~3.93x       |
| 10,000  | 86.822 ± 88.229           | 28.547 ± 16.244                 | ~3.04x       |
| 100,000 | 2648.707 ± 3203.980       | 1112.368 ± 817.265              | ~2.38x       |

##### Operation `removeIf`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.277 ± 0.207             | 0.226 ± 0.150                   | ~1.23x       |
| 1000    | 4.405 ± 0.150             | 1.960 ± 0.480                   | ~2.25x       |
| 10,000  | 36.416 ± 1.372            | 85.168 ± 8.398                  | ~0.43x       |
| 100,000 | 504.559 ± 150.290         | 914.345 ± 56.192                | ~0.55x       |

##### Operation `clear`

| Size    | java.util.HashSet (µs/op) | fastutil.IntOpenHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------------|--------------|
| 100     | 0.082 ± 0.031             | 0.029 ± 0.049                   | ~2.84x       |
| 1000    | 0.529 ± 0.098             | 0.102 ± 0.058                   | ~5.19x       |
| 10,000  | 3.837 ± 0.188             | 1.027 ± 0.557                   | ~3.74x       |
| 100,000 | 66.429 ± 50.023           | 21.688 ± 14.386                 | ~3.06x       |

##### Observations

- **add**: `fastutil.IntOpenHashSet` is **3.75x to 6.26x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (hit)**: `fastutil.IntOpenHashSet` is **1.16x to 3.45x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (miss)**: Mixed results; `fastutil.IntOpenHashSet` is faster at 100, 1,000 (up to 1.98x) and `java.util.HashSet` is faster at 10,000, 100,000 (up to 2.26x).
- **remove**: Mixed results; `fastutil.IntOpenHashSet` is faster at 1,000 (up to 2.10x) and `java.util.HashSet` is faster at 100, 10,000, 100,000 (up to 1.50x).
- **iterate**: Mixed results; `fastutil.IntOpenHashSet` is faster at 100, 1,000, 10,000 (up to 6.63x) and `java.util.HashSet` is faster at 100,000 (up to 1.45x).
- **addAll**: `fastutil.IntOpenHashSet` is **2.38x to 3.93x faster** at all sizes, with the largest gain at 1,000 elements.
- **removeIf**: Mixed results; `fastutil.IntOpenHashSet` is faster at 100, 1,000 (up to 2.25x) and `java.util.HashSet` is faster at 10,000, 100,000 (up to 2.34x).
- **clear**: `fastutil.IntOpenHashSet` is **2.84x to 5.19x faster** at all sizes, with the largest gain at 1,000 elements.

#### ArrayList vs IntArrayList

The tables below present the benchmark results comparing `java.util.ArrayList<Integer>` and `it.unimi.dsi.fastutil.ints.IntArrayList` for the `add`, `get`, `contains` (hit/miss), `indexOf` (hit/miss), `set`, insertions and deletions at the beginning and middle, `remove` at the end, `iterate`, `sort` and `clear` operations.

##### Operation `add`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.165 ± 0.079               | 0.064 ± 0.038                 | ~2.58x       |
| 1000    | 4.133 ± 11.577              | 0.924 ± 3.009                 | ~4.47x       |
| 10,000  | 34.779 ± 63.599             | 7.870 ± 10.274                | ~4.42x       |
| 100,000 | 313.563 ± 733.243           | 59.614 ± 141.192              | ~5.26x       |

##### Operation `get`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.409 ± 0.017               | 0.423 ± 0.006                 | ~0.97x       |
| 1000    | 3.778 ± 0.082               | 3.779 ± 0.049                 | ~1.00x       |
| 10,000  | 37.437 ± 0.426              | 37.681 ± 0.356                | ~0.99x       |
| 100,000 | 384.441 ± 46.430            | 376.497 ± 4.476               | ~1.02x       |

##### Operation `contains (hit)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.014 ± 0.001               | 0.007 ± 0.000                 | ~1.91x       |
| 1000    | 0.135 ± 0.006               | 0.062 ± 0.001                 | ~2.18x       |
| 10,000  | 1.621 ± 0.041               | 0.603 ± 0.026                 | ~2.69x       |
| 100,000 | 19.746 ± 0.269              | 5.572 ± 1.158                 | ~3.54x       |

##### Operation `contains (miss)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.027 ± 0.001               | 0.007 ± 0.000                 | ~3.60x       |
| 1000    | 0.258 ± 0.004               | 0.070 ± 0.001                 | ~3.70x       |
| 10,000  | 3.150 ± 0.989               | 0.712 ± 0.021                 | ~4.42x       |
| 100,000 | 37.605 ± 17.019             | 7.008 ± 0.078                 | ~5.37x       |

##### Operation `indexOf (hit)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.012 ± 0.002               | 0.007 ± 0.001                 | ~1.68x       |
| 1000    | 0.135 ± 0.007               | 0.062 ± 0.002                 | ~2.17x       |
| 10,000  | 1.747 ± 0.025               | 0.574 ± 0.007                 | ~3.04x       |
| 100,000 | 19.801 ± 0.219              | 5.257 ± 0.245                 | ~3.77x       |

##### Operation `indexOf (miss)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.027 ± 0.000               | 0.007 ± 0.000                 | ~3.58x       |
| 1000    | 0.260 ± 0.012               | 0.071 ± 0.002                 | ~3.68x       |
| 10,000  | 3.237 ± 0.934               | 0.708 ± 0.014                 | ~4.57x       |
| 100,000 | 38.066 ± 17.418             | 7.043 ± 0.202                 | ~5.40x       |

##### Operation `set (middle)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.017 ± 0.001               | 0.017 ± 0.000                 | ~1.02x       |
| 1000    | 0.029 ± 0.039               | 0.026 ± 0.037                 | ~1.11x       |
| 10,000  | 0.130 ± 0.223               | 0.104 ± 0.142                 | ~1.25x       |
| 100,000 | 0.512 ± 0.417               | 0.330 ± 0.265                 | ~1.55x       |

##### Operation `insert at zero`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.093 ± 0.090               | 0.083 ± 0.097                 | ~1.13x       |
| 1000    | 0.745 ± 1.033               | 0.605 ± 0.900                 | ~1.23x       |
| 10,000  | 10.833 ± 34.270             | 6.865 ± 11.526                | ~1.58x       |
| 100,000 | 92.697 ± 333.818            | 71.775 ± 264.502              | ~1.29x       |

##### Operation `insert at middle`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.075 ± 0.091               | 0.076 ± 0.081                 | ~0.99x       |
| 1000    | 1.657 ± 6.003               | 1.528 ± 5.813                 | ~1.08x       |
| 10,000  | 14.014 ± 51.047             | 12.368 ± 46.748               | ~1.13x       |
| 100,000 | 74.818 ± 217.457            | 73.419 ± 186.744              | ~1.02x       |

##### Operation `remove (end)`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.066 ± 0.005               | 0.034 ± 0.001                 | ~1.93x       |
| 1000    | 1.226 ± 0.868               | 0.235 ± 0.055                 | ~5.22x       |
| 10,000  | 13.137 ± 0.511              | 2.196 ± 0.072                 | ~5.98x       |
| 100,000 | 130.685 ± 5.098             | 21.222 ± 0.797                | ~6.16x       |

##### Operation `remove at zero`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.024 ± 0.001               | 0.021 ± 0.001                 | ~1.14x       |
| 1000    | 0.055 ± 0.039               | 0.048 ± 0.047                 | ~1.13x       |
| 10,000  | 0.445 ± 0.382               | 0.443 ± 0.221                 | ~1.01x       |
| 100,000 | 8.107 ± 2.399               | 8.189 ± 2.657                 | ~0.99x       |

##### Operation `remove at middle`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.024 ± 0.001               | 0.021 ± 0.001                 | ~1.15x       |
| 1000    | 0.051 ± 0.036               | 0.037 ± 0.041                 | ~1.37x       |
| 10,000  | 0.284 ± 0.260               | 0.232 ± 0.073                 | ~1.23x       |
| 100,000 | 4.225 ± 1.748               | 4.019 ± 1.895                 | ~1.05x       |

##### Operation `iterate`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.030 ± 0.001               | 0.020 ± 0.000                 | ~1.50x       |
| 1000    | 0.230 ± 0.055               | 0.103 ± 0.083                 | ~2.23x       |
| 10,000  | 2.253 ± 0.615               | 0.767 ± 0.264                 | ~2.94x       |
| 100,000 | 35.079 ± 4.230              | 7.850 ± 2.229                 | ~4.47x       |

##### Operation `sort`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 1.025 ± 0.082               | 0.453 ± 0.056                 | ~2.26x       |
| 1000    | 19.360 ± 0.408              | 5.500 ± 0.491                 | ~3.52x       |
| 10,000  | 635.552 ± 21.677            | 352.842 ± 26.037              | ~1.80x       |
| 100,000 | 8671.456 ± 645.217          | 5032.115 ± 399.274            | ~1.72x       |

##### Operation `clear`

| Size    | java.util.ArrayList (µs/op) | fastutil.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-------------------------------|--------------|
| 100     | 0.036 ± 0.002               | 0.016 ± 0.000                 | ~2.18x       |
| 1000    | 0.233 ± 0.051               | 0.025 ± 0.039                 | ~9.28x       |
| 10,000  | 2.271 ± 0.182               | 0.093 ± 0.095                 | ~24.54x      |
| 100,000 | 20.909 ± 0.972              | 0.267 ± 0.314                 | ~78.24x      |

##### Observations

- **add**: `fastutil.IntArrayList` is **2.58x to 5.26x faster** at all sizes, with the largest gain at 100,000 elements.
- **get**: Mixed results; `fastutil.IntArrayList` is faster at 100,000 (up to 1.02x) and `java.util.ArrayList` is faster at 100, 1,000, 10,000 (up to 1.03x).
- **contains (hit)**: `fastutil.IntArrayList` is **1.91x to 3.54x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (miss)**: `fastutil.IntArrayList` is **3.60x to 5.37x faster** at all sizes, with the largest gain at 100,000 elements.
- **indexOf (hit)**: `fastutil.IntArrayList` is **1.68x to 3.77x faster** at all sizes, with the largest gain at 100,000 elements.
- **indexOf (miss)**: `fastutil.IntArrayList` is **3.58x to 5.40x faster** at all sizes, with the largest gain at 100,000 elements.
- **set (middle)**: `fastutil.IntArrayList` is **1.02x to 1.55x faster** at all sizes, with the largest gain at 100,000 elements.
- **insert at zero**: `fastutil.IntArrayList` is **1.13x to 1.58x faster** at all sizes, with the largest gain at 10,000 elements.
- **insert at middle**: Mixed results; `fastutil.IntArrayList` is faster at 1,000, 10,000, 100,000 (up to 1.13x) and `java.util.ArrayList` is faster at 100 (up to 1.01x).
- **remove (end)**: `fastutil.IntArrayList` is **1.93x to 6.16x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove at zero**: Mixed results; `fastutil.IntArrayList` is faster at 100, 1,000, 10,000 (up to 1.14x) and `java.util.ArrayList` is faster at 100,000 (up to 1.01x).
- **remove at middle**: `fastutil.IntArrayList` is **1.05x to 1.37x faster** at all sizes, with the largest gain at 1,000 elements.
- **iterate**: `fastutil.IntArrayList` is **1.50x to 4.47x faster** at all sizes, with the largest gain at 100,000 elements.
- **sort**: `fastutil.IntArrayList` is **1.72x to 3.52x faster** at all sizes, with the largest gain at 1,000 elements.
- **clear**: `fastutil.IntArrayList` is **2.18x to 78.24x faster** at all sizes, with the largest gain at 100,000 elements.

#### HashMap vs Int2IntOpenHashMap

The tables below present the benchmark results comparing `java.util.HashMap<Integer, Integer>` and `it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap` for the `put`, `get` (hit/miss), `containsKey` (hit/miss), `putExisting`, `putAll`, `remove`, `iterate` over keys, values and entries, and `clear` operations.

##### Operation `put`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.652 ± 0.302             | 0.315 ± 0.125                       | ~2.07x       |
| 1000    | 7.593 ± 10.467            | 2.424 ± 1.092                       | ~3.13x       |
| 10,000  | 94.634 ± 199.694          | 37.026 ± 53.898                     | ~2.56x       |
| 100,000 | 2523.301 ± 4509.740       | 844.044 ± 563.056                   | ~2.99x       |

##### Operation `get (hit)`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.514 ± 0.579             | 0.875 ± 0.293                       | ~0.59x       |
| 1000    | 6.071 ± 2.440             | 6.432 ± 1.417                       | ~0.94x       |
| 10,000  | 70.447 ± 21.384           | 75.339 ± 1.535                      | ~0.94x       |
| 100,000 | 2445.129 ± 2113.097       | 728.411 ± 189.428                   | ~3.36x       |

##### Operation `get (miss)`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.285 ± 0.184             | 0.149 ± 0.101                       | ~1.91x       |
| 1000    | 2.318 ± 1.999             | 1.424 ± 0.138                       | ~1.63x       |
| 10,000  | 22.424 ± 38.448           | 33.499 ± 22.629                     | ~0.67x       |
| 100,000 | 360.216 ± 546.125         | 646.375 ± 48.364                    | ~0.56x       |

##### Operation `containsKey (hit)`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.132 ± 0.057             | 0.136 ± 0.077                       | ~0.97x       |
| 1000    | 2.300 ± 1.531             | 1.322 ± 0.039                       | ~1.74x       |
| 10,000  | 29.965 ± 48.514           | 15.363 ± 3.431                      | ~1.95x       |
| 100,000 | 1077.586 ± 1653.282       | 308.253 ± 100.221                   | ~3.50x       |

##### Operation `containsKey (miss)`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.265 ± 0.393             | 0.151 ± 0.081                       | ~1.76x       |
| 1000    | 2.181 ± 2.311             | 1.446 ± 0.104                       | ~1.51x       |
| 10,000  | 23.075 ± 41.157           | 31.471 ± 14.434                     | ~0.73x       |
| 100,000 | 352.806 ± 343.832         | 649.667 ± 88.187                    | ~0.54x       |

##### Operation `putExisting`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.335 ± 0.041             | 0.126 ± 0.042                       | ~2.66x       |
| 1000    | 6.709 ± 5.092             | 1.138 ± 0.110                       | ~5.89x       |
| 10,000  | 69.064 ± 67.975           | 30.235 ± 8.787                      | ~2.28x       |
| 100,000 | 1908.976 ± 2557.002       | 602.512 ± 134.302                   | ~3.17x       |

##### Operation `putAll`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.887 ± 0.632             | 0.537 ± 0.484                       | ~1.65x       |
| 1000    | 9.421 ± 11.897            | 3.631 ± 2.574                       | ~2.59x       |
| 10,000  | 82.353 ± 90.580           | 36.092 ± 22.321                     | ~2.28x       |
| 100,000 | 2009.830 ± 2118.009       | 1198.040 ± 1456.346                 | ~1.68x       |

##### Operation `remove`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.141 ± 0.048             | 0.251 ± 0.049                       | ~0.56x       |
| 1000    | 2.797 ± 1.567             | 2.326 ± 0.140                       | ~1.20x       |
| 10,000  | 32.485 ± 37.852           | 50.833 ± 22.746                     | ~0.64x       |
| 100,000 | 1025.420 ± 1321.172       | 758.053 ± 194.346                   | ~1.35x       |

##### Operation `iterate`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.148 ± 0.030             | 0.085 ± 0.042                       | ~1.75x       |
| 1000    | 1.152 ± 0.203             | 0.465 ± 0.224                       | ~2.48x       |
| 10,000  | 12.889 ± 1.552            | 13.664 ± 6.083                      | ~0.94x       |
| 100,000 | 605.387 ± 348.771         | 585.081 ± 53.870                    | ~1.03x       |

##### Operation `keySet iterate`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.132 ± 0.033             | 0.087 ± 0.040                       | ~1.52x       |
| 1000    | 1.026 ± 0.349             | 0.424 ± 0.335                       | ~2.42x       |
| 10,000  | 10.281 ± 2.017            | 8.540 ± 6.335                       | ~1.20x       |
| 100,000 | 316.525 ± 183.840         | 580.510 ± 21.999                    | ~0.55x       |

##### Operation `values iterate`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.131 ± 0.037             | 0.092 ± 0.040                       | ~1.43x       |
| 1000    | 0.981 ± 0.214             | 0.468 ± 0.176                       | ~2.10x       |
| 10,000  | 10.616 ± 2.126            | 16.879 ± 8.948                      | ~0.63x       |
| 100,000 | 367.517 ± 162.466         | 597.773 ± 35.736                    | ~0.61x       |

##### Operation `entrySet iterate`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.159 ± 0.042             | 0.098 ± 0.040                       | ~1.63x       |
| 1000    | 1.315 ± 0.310             | 0.515 ± 0.234                       | ~2.55x       |
| 10,000  | 15.277 ± 2.238            | 10.629 ± 4.558                      | ~1.44x       |
| 100,000 | 597.649 ± 269.512         | 598.797 ± 42.018                    | ~1.00x       |

##### Operation `clear`

| Size    | java.util.HashMap (µs/op) | fastutil.Int2IntOpenHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------------|--------------|
| 100     | 0.084 ± 0.053             | 0.029 ± 0.044                       | ~2.90x       |
| 1000    | 0.523 ± 0.075             | 0.110 ± 0.043                       | ~4.74x       |
| 10,000  | 3.901 ± 0.272             | 0.884 ± 0.329                       | ~4.41x       |
| 100,000 | 65.330 ± 34.525           | 20.354 ± 8.394                      | ~3.21x       |

##### Observations

- **put**: `fastutil.Int2IntOpenHashMap` is **2.07x to 3.13x faster** at all sizes, with the largest gain at 1,000 elements.
- **get (hit)**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100,000 (up to 3.36x) and `java.util.HashMap` is faster at 100, 1,000, 10,000 (up to 1.70x).
- **get (miss)**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000 (up to 1.91x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 1.79x).
- **containsKey (hit)**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 1,000, 10,000, 100,000 (up to 3.50x) and `java.util.HashMap` is faster at 100 (up to 1.03x).
- **containsKey (miss)**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000 (up to 1.76x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 1.84x).
- **putExisting**: `fastutil.Int2IntOpenHashMap` is **2.28x to 5.89x faster** at all sizes, with the largest gain at 1,000 elements.
- **putAll**: `fastutil.Int2IntOpenHashMap` is **1.65x to 2.59x faster** at all sizes, with the largest gain at 1,000 elements.
- **remove**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 1,000, 100,000 (up to 1.35x) and `java.util.HashMap` is faster at 100, 10,000 (up to 1.78x).
- **iterate**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000, 100,000 (up to 2.48x) and `java.util.HashMap` is faster at 10,000 (up to 1.06x).
- **keySet iterate**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000, 10,000 (up to 2.42x) and `java.util.HashMap` is faster at 100,000 (up to 1.83x).
- **values iterate**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000 (up to 2.10x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 1.63x).
- **entrySet iterate**: Mixed results; `fastutil.Int2IntOpenHashMap` is faster at 100, 1,000, 10,000 (up to 2.55x) and `java.util.HashMap` is faster at 100,000 (up to 1.00x).
- **clear**: `fastutil.Int2IntOpenHashMap` is **2.90x to 4.74x faster** at all sizes, with the largest gain at 1,000 elements.

### agrona

Times are in microseconds (µs/op), measured with JMH (2 warm-up iterations, 5 measurement iterations, 1 fork).

#### ArrayList vs Agrona IntArrayList

The tables below present the benchmark results comparing `java.util.ArrayList<Integer>` and `org.agrona.collections.IntArrayList` for the `add`, `get`, `contains` (hit/miss), `indexOf` (hit/miss), `set`, insertions and deletions at the beginning and middle, `remove` at the end, `iterate` and `clear` operations. Note that sorting is not available for Agrona's `IntArrayList`.

##### Operation `add`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.213 ± 0.052               | 0.122 ± 0.416               | ~1.75x       |
| 1000    | 3.136 ± 3.685               | 0.679 ± 1.120               | ~4.62x       |
| 10,000  | 53.010 ± 177.706            | 11.329 ± 40.040             | ~4.68x       |
| 100,000 | 402.773 ± 1102.882          | 103.833 ± 305.560           | ~3.88x       |

##### Operation `get`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.441 ± 0.014               | 0.437 ± 0.007               | ~1.01x       |
| 1000    | 3.882 ± 0.949               | 3.900 ± 1.000               | ~1.00x       |
| 10,000  | 37.176 ± 0.641              | 37.531 ± 2.195              | ~0.99x       |
| 100,000 | 371.173 ± 6.154             | 373.420 ± 6.459             | ~0.99x       |

##### Operation `contains (hit)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.014 ± 0.003               | 0.007 ± 0.000               | ~2.01x       |
| 1000    | 0.134 ± 0.002               | 0.063 ± 0.001               | ~2.11x       |
| 10,000  | 1.425 ± 0.021               | 0.680 ± 0.034               | ~2.10x       |
| 100,000 | 16.160 ± 0.609              | 6.091 ± 0.420               | ~2.65x       |

##### Operation `contains (miss)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.027 ± 0.000               | 0.007 ± 0.000               | ~3.58x       |
| 1000    | 0.262 ± 0.014               | 0.075 ± 0.003               | ~3.49x       |
| 10,000  | 2.712 ± 0.394               | 0.697 ± 0.002               | ~3.89x       |
| 100,000 | 31.855 ± 2.390              | 8.483 ± 3.918               | ~3.76x       |

##### Operation `indexOf (hit)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.012 ± 0.001               | 0.008 ± 0.000               | ~1.51x       |
| 1000    | 0.134 ± 0.003               | 0.062 ± 0.001               | ~2.18x       |
| 10,000  | 1.427 ± 0.007               | 0.571 ± 0.011               | ~2.50x       |
| 100,000 | 16.148 ± 1.067              | 6.170 ± 0.437               | ~2.62x       |

##### Operation `indexOf (miss)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.027 ± 0.001               | 0.008 ± 0.000               | ~3.54x       |
| 1000    | 0.261 ± 0.017               | 0.070 ± 0.002               | ~3.75x       |
| 10,000  | 2.837 ± 0.162               | 0.703 ± 0.018               | ~4.04x       |
| 100,000 | 31.939 ± 0.392              | 6.994 ± 0.072               | ~4.57x       |

##### Operation `set (middle)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.017 ± 0.001               | 0.016 ± 0.001               | ~1.02x       |
| 1000    | 0.017 ± 0.001               | 0.017 ± 0.002               | ~1.02x       |
| 10,000  | 0.101 ± 0.297               | 0.123 ± 0.507               | ~0.83x       |
| 100,000 | 0.192 ± 0.156               | 0.261 ± 0.407               | ~0.74x       |

##### Operation `insert at zero`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.228 ± 0.622               | 0.214 ± 0.774               | ~1.07x       |
| 1000    | 1.595 ± 6.075               | 1.044 ± 3.742               | ~1.53x       |
| 10,000  | 10.336 ± 28.710             | 7.826 ± 16.839              | ~1.32x       |
| 100,000 | 160.863 ± 648.949           | 109.285 ± 341.334           | ~1.47x       |

##### Operation `insert at middle`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.081 ± 0.089               | 0.070 ± 0.079               | ~1.16x       |
| 1000    | 1.281 ± 4.376               | 0.767 ± 1.339               | ~1.67x       |
| 10,000  | 16.006 ± 70.080             | 13.522 ± 52.543             | ~1.18x       |
| 100,000 | 190.946 ± 650.411           | 118.739 ± 441.821           | ~1.61x       |

##### Operation `remove (end)`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.081 ± 0.004               | 0.040 ± 0.001               | ~2.04x       |
| 1000    | 0.778 ± 0.849               | 0.287 ± 0.027               | ~2.71x       |
| 10,000  | 12.911 ± 0.445              | 2.604 ± 0.079               | ~4.96x       |
| 100,000 | 129.802 ± 4.108             | 26.100 ± 1.122              | ~4.97x       |

##### Operation `remove at zero`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.024 ± 0.004               | 0.021 ± 0.002               | ~1.15x       |
| 1000    | 0.046 ± 0.039               | 0.035 ± 0.000               | ~1.31x       |
| 10,000  | 0.375 ± 0.839               | 0.325 ± 0.562               | ~1.15x       |
| 100,000 | 4.246 ± 1.189               | 2.364 ± 0.372               | ~1.80x       |

##### Operation `remove at middle`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.023 ± 0.001               | 0.021 ± 0.001               | ~1.11x       |
| 1000    | 0.032 ± 0.002               | 0.029 ± 0.004               | ~1.12x       |
| 10,000  | 0.300 ± 0.815               | 0.196 ± 0.444               | ~1.54x       |
| 100,000 | 2.244 ± 1.522               | 1.252 ± 0.390               | ~1.79x       |

##### Operation `iterate`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.030 ± 0.001               | 0.020 ± 0.001               | ~1.50x       |
| 1000    | 0.165 ± 0.027               | 0.065 ± 0.029               | ~2.55x       |
| 10,000  | 2.026 ± 0.258               | 0.703 ± 0.349               | ~2.88x       |
| 100,000 | 29.812 ± 4.816              | 6.075 ± 0.094               | ~4.91x       |

##### Operation `clear`

| Size    | java.util.ArrayList (µs/op) | agrona.IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|-----------------------------|--------------|
| 100     | 0.035 ± 0.000               | 0.016 ± 0.001               | ~2.15x       |
| 1000    | 0.229 ± 0.025               | 0.017 ± 0.001               | ~13.39x      |
| 10,000  | 2.175 ± 0.092               | 0.091 ± 0.289               | ~23.91x      |
| 100,000 | 20.563 ± 0.606              | 0.153 ± 0.169               | ~134.76x     |

##### Observations

- **add**: `agrona.IntArrayList` is **1.75x to 4.68x faster** at all sizes, with the largest gain at 10,000 elements.
- **get**: Mixed results; `agrona.IntArrayList` is faster at 100 (up to 1.01x) and `java.util.ArrayList` is faster at 1,000, 10,000, 100,000 (up to 1.01x).
- **contains (hit)**: `agrona.IntArrayList` is **2.01x to 2.65x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (miss)**: `agrona.IntArrayList` is **3.49x to 3.89x faster** at all sizes, with the largest gain at 10,000 elements.
- **indexOf (hit)**: `agrona.IntArrayList` is **1.51x to 2.62x faster** at all sizes, with the largest gain at 100,000 elements.
- **indexOf (miss)**: `agrona.IntArrayList` is **3.54x to 4.57x faster** at all sizes, with the largest gain at 100,000 elements.
- **set (middle)**: Mixed results; `agrona.IntArrayList` is faster at 100, 1,000 (up to 1.02x) and `java.util.ArrayList` is faster at 10,000, 100,000 (up to 1.36x).
- **insert at zero**: `agrona.IntArrayList` is **1.07x to 1.53x faster** at all sizes, with the largest gain at 1,000 elements.
- **insert at middle**: `agrona.IntArrayList` is **1.16x to 1.67x faster** at all sizes, with the largest gain at 1,000 elements.
- **remove (end)**: `agrona.IntArrayList` is **2.04x to 4.97x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove at zero**: `agrona.IntArrayList` is **1.15x to 1.80x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove at middle**: `agrona.IntArrayList` is **1.11x to 1.79x faster** at all sizes, with the largest gain at 100,000 elements.
- **iterate**: `agrona.IntArrayList` is **1.50x to 4.91x faster** at all sizes, with the largest gain at 100,000 elements.
- **clear**: `agrona.IntArrayList` is **2.15x to 134.76x faster** at all sizes, with the largest gain at 100,000 elements.

#### HashMap vs Agrona Int2IntHashMap

The tables below present the benchmark results comparing `java.util.HashMap<Integer, Integer>` and `org.agrona.collections.Int2IntHashMap` for the `put`, `get` (hit/miss), `containsKey` (hit/miss), `putExisting`, `putAll`, `remove`, `iterate` over keys, values and entries, and `clear` operations.

##### Operation `put`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.692 ± 0.592             | 0.391 ± 0.145                 | ~1.77x       |
| 1000    | 9.180 ± 19.496            | 3.447 ± 2.330                 | ~2.66x       |
| 10,000  | 97.588 ± 146.506          | 38.886 ± 26.159               | ~2.51x       |
| 100,000 | 2611.563 ± 4535.181       | 1753.358 ± 2578.362           | ~1.49x       |

##### Operation `get (hit)`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.488 ± 0.011             | 0.690 ± 0.016                 | ~0.71x       |
| 1000    | 5.911 ± 2.119             | 7.886 ± 0.409                 | ~0.75x       |
| 10,000  | 65.177 ± 40.316           | 93.387 ± 2.130                | ~0.70x       |
| 100,000 | 1709.288 ± 1717.680       | 811.753 ± 111.334             | ~2.11x       |

##### Operation `get (miss)`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.217 ± 0.098             | 0.150 ± 0.004                 | ~1.45x       |
| 1000    | 1.970 ± 2.356             | 1.757 ± 0.051                 | ~1.12x       |
| 10,000  | 26.031 ± 55.534           | 37.635 ± 17.295               | ~0.69x       |
| 100,000 | 490.672 ± 311.797         | 763.418 ± 53.519              | ~0.64x       |

##### Operation `containsKey (hit)`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.167 ± 0.015             | 0.157 ± 0.012                 | ~1.07x       |
| 1000    | 2.448 ± 1.644             | 3.110 ± 0.263                 | ~0.79x       |
| 10,000  | 29.161 ± 18.149           | 23.415 ± 10.037               | ~1.25x       |
| 100,000 | 852.658 ± 1539.336        | 441.143 ± 46.804              | ~1.93x       |

##### Operation `containsKey (miss)`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.211 ± 0.104             | 0.148 ± 0.003                 | ~1.43x       |
| 1000    | 2.500 ± 3.951             | 2.056 ± 0.095                 | ~1.22x       |
| 10,000  | 20.032 ± 11.158           | 45.014 ± 30.586               | ~0.45x       |
| 100,000 | 743.342 ± 1574.370        | 830.291 ± 213.343             | ~0.90x       |

##### Operation `putExisting`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.415 ± 0.012             | 0.187 ± 0.021                 | ~2.22x       |
| 1000    | 6.456 ± 4.120             | 1.971 ± 0.059                 | ~3.28x       |
| 10,000  | 72.002 ± 62.184           | 30.979 ± 2.771                | ~2.32x       |
| 100,000 | 1407.259 ± 1681.696       | 477.698 ± 22.050              | ~2.95x       |

##### Operation `putAll`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.797 ± 0.615             | 0.630 ± 0.298                 | ~1.27x       |
| 1000    | 7.684 ± 3.668             | 5.270 ± 3.193                 | ~1.46x       |
| 10,000  | 85.378 ± 69.784           | 58.409 ± 35.692               | ~1.46x       |
| 100,000 | 2229.435 ± 780.892        | 1353.642 ± 952.195            | ~1.65x       |

##### Operation `remove`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.127 ± 0.006             | 0.260 ± 0.118                 | ~0.49x       |
| 1000    | 3.020 ± 2.277             | 3.642 ± 0.094                 | ~0.83x       |
| 10,000  | 34.426 ± 32.550           | 83.559 ± 41.864               | ~0.41x       |
| 100,000 | 588.743 ± 1158.581        | 1003.945 ± 78.742             | ~0.59x       |

##### Operation `iterate`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.131 ± 0.027             | 0.097 ± 0.032                 | ~1.35x       |
| 1000    | 1.346 ± 0.043             | 0.752 ± 0.023                 | ~1.79x       |
| 10,000  | 13.335 ± 3.150            | 16.172 ± 10.914               | ~0.82x       |
| 100,000 | 432.203 ± 434.775         | 661.894 ± 178.583             | ~0.65x       |

##### Operation `keySet iterate`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.176 ± 0.007             | 0.194 ± 0.013                 | ~0.91x       |
| 1000    | 1.740 ± 0.017             | 1.894 ± 0.169                 | ~0.92x       |
| 10,000  | 20.294 ± 6.525            | 20.963 ± 9.520                | ~0.97x       |
| 100,000 | 577.286 ± 462.715         | 685.715 ± 45.137              | ~0.84x       |

##### Operation `values iterate`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.175 ± 0.006             | 0.211 ± 0.015                 | ~0.83x       |
| 1000    | 1.740 ± 0.084             | 1.933 ± 0.040                 | ~0.90x       |
| 10,000  | 17.968 ± 2.540            | 18.774 ± 2.256                | ~0.96x       |
| 100,000 | 469.346 ± 153.251         | 696.160 ± 44.051              | ~0.67x       |

##### Operation `entrySet iterate`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.194 ± 0.008             | 0.227 ± 0.025                 | ~0.85x       |
| 1000    | 1.647 ± 0.083             | 2.030 ± 0.051                 | ~0.81x       |
| 10,000  | 20.566 ± 2.106            | 23.633 ± 3.585                | ~0.87x       |
| 100,000 | 552.289 ± 95.285          | 752.776 ± 184.255             | ~0.73x       |

##### Operation `clear`

| Size    | java.util.HashMap (µs/op) | agrona.Int2IntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.077 ± 0.012             | 0.021 ± 0.006                 | ~3.76x       |
| 1000    | 0.507 ± 0.037             | 0.105 ± 0.042                 | ~4.82x       |
| 10,000  | 3.700 ± 0.276             | 0.684 ± 0.142                 | ~5.41x       |
| 100,000 | 58.380 ± 5.886            | 19.287 ± 15.328               | ~3.03x       |

##### Observations

- **put**: `agrona.Int2IntHashMap` is **1.49x to 2.66x faster** at all sizes, with the largest gain at 1,000 elements.
- **get (hit)**: Mixed results; `agrona.Int2IntHashMap` is faster at 100,000 (up to 2.11x) and `java.util.HashMap` is faster at 100, 1,000, 10,000 (up to 1.43x).
- **get (miss)**: Mixed results; `agrona.Int2IntHashMap` is faster at 100, 1,000 (up to 1.45x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 1.56x).
- **containsKey (hit)**: Mixed results; `agrona.Int2IntHashMap` is faster at 100, 10,000, 100,000 (up to 1.93x) and `java.util.HashMap` is faster at 1,000 (up to 1.27x).
- **containsKey (miss)**: Mixed results; `agrona.Int2IntHashMap` is faster at 100, 1,000 (up to 1.43x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 2.25x).
- **putExisting**: `agrona.Int2IntHashMap` is **2.22x to 3.28x faster** at all sizes, with the largest gain at 1,000 elements.
- **putAll**: `agrona.Int2IntHashMap` is **1.27x to 1.65x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove**: `java.util.HashMap` is **1.21x to 2.43x faster** at all sizes, with the largest gain at 10,000 elements.
- **iterate**: Mixed results; `agrona.Int2IntHashMap` is faster at 100, 1,000 (up to 1.79x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 1.53x).
- **keySet iterate**: `java.util.HashMap` is **1.03x to 1.19x faster** at all sizes, with the largest gain at 100,000 elements.
- **values iterate**: `java.util.HashMap` is **1.04x to 1.48x faster** at all sizes, with the largest gain at 100,000 elements.
- **entrySet iterate**: `java.util.HashMap` is **1.15x to 1.36x faster** at all sizes, with the largest gain at 100,000 elements.
- **clear**: `agrona.Int2IntHashMap` is **3.03x to 5.41x faster** at all sizes, with the largest gain at 10,000 elements.

#### HashSet vs Agrona IntHashSet

The tables below present the benchmark results comparing `java.util.HashSet<Integer>` and `org.agrona.collections.IntHashSet` for the `add`, `contains` (hit/miss), `remove`, `iterate`, `addAll`, `removeIf` and `clear` operations.

##### Operation `add`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.676 ± 0.826             | 0.224 ± 0.076             | ~3.02x       |
| 1000    | 6.973 ± 8.399             | 1.772 ± 1.248             | ~3.93x       |
| 10,000  | 86.071 ± 139.457          | 25.676 ± 9.556            | ~3.35x       |
| 100,000 | 4399.207 ± 10108.633      | 524.576 ± 506.697         | ~8.39x       |

##### Operation `contains (hit)`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.230 ± 0.290             | 0.101 ± 0.004             | ~2.27x       |
| 1000    | 2.347 ± 0.815             | 1.024 ± 0.038             | ~2.29x       |
| 10,000  | 27.446 ± 19.787           | 15.212 ± 7.812            | ~1.80x       |
| 100,000 | 736.496 ± 220.252         | 347.262 ± 44.417          | ~2.12x       |

##### Operation `contains (miss)`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.214 ± 0.125             | 0.103 ± 0.012             | ~2.08x       |
| 1000    | 2.145 ± 1.750             | 1.125 ± 0.062             | ~1.91x       |
| 10,000  | 30.926 ± 75.936           | 42.297 ± 2.900            | ~0.73x       |
| 100,000 | 524.607 ± 685.519         | 661.758 ± 15.495          | ~0.79x       |

##### Operation `remove`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.149 ± 0.007             | 0.181 ± 0.002             | ~0.82x       |
| 1000    | 3.422 ± 1.858             | 2.408 ± 0.078             | ~1.42x       |
| 10,000  | 38.162 ± 25.250           | 91.702 ± 23.183           | ~0.42x       |
| 100,000 | 1039.753 ± 1272.013       | 829.908 ± 66.414          | ~1.25x       |

##### Operation `iterate`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.175 ± 0.010             | 0.063 ± 0.105             | ~2.79x       |
| 1000    | 2.880 ± 0.051             | 0.425 ± 0.057             | ~6.78x       |
| 10,000  | 26.112 ± 1.623            | 10.668 ± 6.113            | ~2.45x       |
| 100,000 | 497.680 ± 393.295         | 587.401 ± 87.766          | ~0.85x       |

##### Operation `addAll`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.857 ± 0.601             | 0.266 ± 0.078             | ~3.22x       |
| 1000    | 8.700 ± 2.724             | 2.119 ± 1.066             | ~4.11x       |
| 10,000  | 90.371 ± 61.162           | 34.365 ± 31.918           | ~2.63x       |
| 100,000 | 1956.563 ± 1045.280       | 1022.641 ± 916.290        | ~1.91x       |

##### Operation `removeIf`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.224 ± 0.020             | 0.194 ± 0.007             | ~1.16x       |
| 1000    | 3.918 ± 0.107             | 1.885 ± 0.030             | ~2.08x       |
| 10,000  | 35.152 ± 1.571            | 56.366 ± 32.558           | ~0.62x       |
| 100,000 | 454.402 ± 53.600          | 1018.101 ± 75.068         | ~0.45x       |

##### Operation `clear`

| Size    | java.util.HashSet (µs/op) | agrona.IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|---------------------------|--------------|
| 100     | 0.079 ± 0.010             | 0.020 ± 0.006             | ~3.91x       |
| 1000    | 0.500 ± 0.026             | 0.073 ± 0.010             | ~6.88x       |
| 10,000  | 3.678 ± 0.403             | 0.468 ± 0.194             | ~7.85x       |
| 100,000 | 58.323 ± 3.765            | 12.023 ± 8.125            | ~4.85x       |

##### Observations

- **add**: `agrona.IntHashSet` is **3.02x to 8.39x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (hit)**: `agrona.IntHashSet` is **1.80x to 2.29x faster** at all sizes, with the largest gain at 1,000 elements.
- **contains (miss)**: Mixed results; `agrona.IntHashSet` is faster at 100, 1,000 (up to 2.08x) and `java.util.HashSet` is faster at 10,000, 100,000 (up to 1.37x).
- **remove**: Mixed results; `agrona.IntHashSet` is faster at 1,000, 100,000 (up to 1.42x) and `java.util.HashSet` is faster at 100, 10,000 (up to 2.40x).
- **iterate**: Mixed results; `agrona.IntHashSet` is faster at 100, 1,000, 10,000 (up to 6.78x) and `java.util.HashSet` is faster at 100,000 (up to 1.18x).
- **addAll**: `agrona.IntHashSet` is **1.91x to 4.11x faster** at all sizes, with the largest gain at 1,000 elements.
- **removeIf**: Mixed results; `agrona.IntHashSet` is faster at 100, 1,000 (up to 2.08x) and `java.util.HashSet` is faster at 10,000, 100,000 (up to 2.24x).
- **clear**: `agrona.IntHashSet` is **3.91x to 7.85x faster** at all sizes, with the largest gain at 10,000 elements.

### eclipse-collections

Times are in microseconds (µs/op), measured with JMH (2 warm-up iterations, 5 measurement iterations, 1 fork).

#### HashSet vs Eclipse IntHashSet

The tables below present the benchmark results comparing `java.util.HashSet<Integer>` and `org.eclipse.collections.impl.set.mutable.primitive.IntHashSet` for the `add`, `contains` (hit/miss), `remove`, `iterate`, `addAll`, `removeIf` and `clear` operations.

##### Operation `add`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.723 ± 0.708             | 0.262 ± 0.179              | ~2.76x       |
| 1000    | 6.864 ± 7.221             | 2.774 ± 0.566              | ~2.47x       |
| 10,000  | 75.358 ± 88.164           | 40.244 ± 18.166            | ~1.87x       |
| 100,000 | 2138.469 ± 3210.586       | 724.197 ± 1135.033         | ~2.95x       |

##### Operation `contains (hit)`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.171 ± 0.153             | 0.131 ± 0.157              | ~1.30x       |
| 1000    | 2.579 ± 2.585             | 1.503 ± 0.092              | ~1.72x       |
| 10,000  | 28.622 ± 21.587           | 16.228 ± 0.915             | ~1.76x       |
| 100,000 | 930.147 ± 1430.208        | 453.172 ± 90.714           | ~2.05x       |

##### Operation `contains (miss)`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.236 ± 0.129             | 0.127 ± 0.043              | ~1.85x       |
| 1000    | 2.188 ± 2.640             | 1.671 ± 0.100              | ~1.31x       |
| 10,000  | 24.950 ± 37.964           | 15.983 ± 1.256             | ~1.56x       |
| 100,000 | 716.096 ± 1361.926        | 768.015 ± 89.162           | ~0.93x       |

##### Operation `remove`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.187 ± 0.059             | 0.202 ± 0.056              | ~0.93x       |
| 1000    | 3.551 ± 1.762             | 1.810 ± 0.137              | ~1.96x       |
| 10,000  | 37.771 ± 14.571           | 31.211 ± 11.729            | ~1.21x       |
| 100,000 | 686.505 ± 1104.843        | 649.194 ± 203.777          | ~1.06x       |

##### Operation `iterate`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.220 ± 0.195             | 0.113 ± 0.191              | ~1.95x       |
| 1000    | 2.888 ± 0.103             | 0.466 ± 0.098              | ~6.20x       |
| 10,000  | 26.768 ± 1.756            | 12.236 ± 5.748             | ~2.19x       |
| 100,000 | 381.653 ± 110.754         | 570.548 ± 33.329           | ~0.67x       |

##### Operation `addAll`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.903 ± 0.457             | 0.256 ± 0.113              | ~3.53x       |
| 1000    | 8.779 ± 5.129             | 2.565 ± 0.709              | ~3.42x       |
| 10,000  | 83.334 ± 35.031           | 40.423 ± 26.375            | ~2.06x       |
| 100,000 | 1924.714 ± 2345.822       | 1285.197 ± 2496.450        | ~1.50x       |

##### Operation `removeIf`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.301 ± 0.113             | 0.236 ± 0.113              | ~1.28x       |
| 1000    | 4.279 ± 0.306             | 1.574 ± 0.117              | ~2.72x       |
| 10,000  | 38.674 ± 1.789            | 39.656 ± 8.099             | ~0.98x       |
| 100,000 | 556.106 ± 398.583         | 965.909 ± 41.957           | ~0.58x       |

##### Operation `clear`

| Size    | java.util.HashSet (µs/op) | Eclipse IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|----------------------------|--------------|
| 100     | 0.141 ± 0.125             | 0.046 ± 0.111              | ~3.08x       |
| 1000    | 0.513 ± 0.049             | 0.085 ± 0.013              | ~6.01x       |
| 10,000  | 3.864 ± 0.322             | 1.028 ± 0.462              | ~3.76x       |
| 100,000 | 61.877 ± 10.681           | 14.338 ± 9.524             | ~4.32x       |

##### Observations

- **add**: `Eclipse IntHashSet` is **1.87x to 2.95x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (hit)**: `Eclipse IntHashSet` is **1.30x to 2.05x faster** at all sizes, with the largest gain at 100,000 elements.
- **contains (miss)**: Mixed results; `Eclipse IntHashSet` is faster at 100, 1,000, 10,000 (up to 1.85x) and `java.util.HashSet` is faster at 100,000 (up to 1.07x).
- **remove**: Mixed results; `Eclipse IntHashSet` is faster at 1,000, 10,000, 100,000 (up to 1.96x) and `java.util.HashSet` is faster at 100 (up to 1.08x).
- **iterate**: Mixed results; `Eclipse IntHashSet` is faster at 100, 1,000, 10,000 (up to 6.20x) and `java.util.HashSet` is faster at 100,000 (up to 1.49x).
- **addAll**: `Eclipse IntHashSet` is **1.50x to 3.53x faster** at all sizes, with the largest gain at 100 elements.
- **removeIf**: Mixed results; `Eclipse IntHashSet` is faster at 100, 1,000 (up to 2.72x) and `java.util.HashSet` is faster at 10,000, 100,000 (up to 1.74x).
- **clear**: `Eclipse IntHashSet` is **3.08x to 6.01x faster** at all sizes, with the largest gain at 1,000 elements.

#### ArrayList vs Eclipse IntArrayList

The tables below present the benchmark results comparing `java.util.ArrayList<Integer>` and `org.eclipse.collections.impl.list.mutable.primitive.IntArrayList` for the `add`, `get`, `contains` (hit/miss), `indexOf` (hit/miss), `set`, insertions and deletions at the beginning and middle, `remove` at the end, `iterate`, `sort` and `clear` operations.

##### Operation `add`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.223 ± 0.140               | 0.094 ± 0.059                | ~2.38x       |
| 1000    | 4.144 ± 8.239               | 1.184 ± 3.990                | ~3.50x       |
| 10,000  | 35.464 ± 64.798             | 5.793 ± 5.193                | ~6.12x       |
| 100,000 | 537.951 ± 1740.282          | 71.638 ± 173.490             | ~7.51x       |

##### Operation `get`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.434 ± 0.043               | 0.452 ± 0.120                | ~0.96x       |
| 1000    | 3.825 ± 0.185               | 3.848 ± 0.160                | ~0.99x       |
| 10,000  | 37.417 ± 0.902              | 37.320 ± 0.653               | ~1.00x       |
| 100,000 | 374.750 ± 7.057             | 377.118 ± 16.835             | ~0.99x       |

##### Operation `contains (hit)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.014 ± 0.000               | 0.007 ± 0.000                | ~1.86x       |
| 1000    | 0.133 ± 0.001               | 0.063 ± 0.002                | ~2.13x       |
| 10,000  | 1.726 ± 0.131               | 0.606 ± 0.016                | ~2.85x       |
| 100,000 | 16.585 ± 6.608              | 5.977 ± 0.179                | ~2.77x       |

##### Operation `contains (miss)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.027 ± 0.000               | 0.009 ± 0.000                | ~2.91x       |
| 1000    | 0.261 ± 0.009               | 0.070 ± 0.002                | ~3.73x       |
| 10,000  | 3.248 ± 0.307               | 0.709 ± 0.071                | ~4.58x       |
| 100,000 | 41.281 ± 19.310             | 6.996 ± 0.163                | ~5.90x       |

##### Operation `indexOf (hit)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.012 ± 0.002               | 0.007 ± 0.001                | ~1.75x       |
| 1000    | 0.134 ± 0.003               | 0.062 ± 0.002                | ~2.16x       |
| 10,000  | 1.732 ± 0.070               | 0.582 ± 0.067                | ~2.98x       |
| 100,000 | 15.381 ± 12.210             | 5.526 ± 0.349                | ~2.78x       |

##### Operation `indexOf (miss)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.027 ± 0.002               | 0.008 ± 0.001                | ~3.59x       |
| 1000    | 0.258 ± 0.007               | 0.070 ± 0.002                | ~3.70x       |
| 10,000  | 3.462 ± 0.584               | 0.707 ± 0.026                | ~4.89x       |
| 100,000 | 39.431 ± 33.374             | 7.053 ± 0.292                | ~5.59x       |

##### Operation `set (middle)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.018 ± 0.002               | 0.017 ± 0.001                | ~1.05x       |
| 1000    | 0.092 ± 0.048               | 0.076 ± 0.086                | ~1.21x       |
| 10,000  | 0.260 ± 0.322               | 0.235 ± 0.220                | ~1.10x       |
| 100,000 | 1.068 ± 4.415               | 1.953 ± 9.928                | ~0.55x       |

##### Operation `insert at zero`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.127 ± 0.131               | 0.090 ± 0.290                | ~1.41x       |
| 1000    | 0.876 ± 2.180               | 0.839 ± 2.608                | ~1.04x       |
| 10,000  | 7.755 ± 20.472              | 12.201 ± 42.771              | ~0.64x       |
| 100,000 | 76.400 ± 234.311            | 120.570 ± 374.080            | ~0.63x       |

##### Operation `insert at middle`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.207 ± 0.615               | 0.171 ± 0.653                | ~1.21x       |
| 1000    | 1.787 ± 6.462               | 1.755 ± 7.674                | ~1.02x       |
| 10,000  | 11.251 ± 30.789             | 11.309 ± 31.063              | ~0.99x       |
| 100,000 | 129.693 ± 496.516           | 76.366 ± 235.582             | ~1.70x       |

##### Operation `remove (end)`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.084 ± 0.022               | 0.066 ± 0.025                | ~1.27x       |
| 1000    | 1.350 ± 0.105               | 0.450 ± 0.063                | ~3.00x       |
| 10,000  | 13.273 ± 0.603              | 4.012 ± 0.458                | ~3.31x       |
| 100,000 | 129.415 ± 6.919             | 35.764 ± 2.442               | ~3.62x       |

##### Operation `remove at zero`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.036 ± 0.013               | 0.039 ± 0.046                | ~0.92x       |
| 1000    | 0.155 ± 0.279               | 0.102 ± 0.064                | ~1.52x       |
| 10,000  | 0.858 ± 0.191               | 0.722 ± 0.335                | ~1.19x       |
| 100,000 | 8.191 ± 5.787               | 8.481 ± 7.786                | ~0.97x       |

##### Operation `remove at middle`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.045 ± 0.033               | 0.038 ± 0.045                | ~1.16x       |
| 1000    | 0.162 ± 0.348               | 0.108 ± 0.056                | ~1.50x       |
| 10,000  | 0.495 ± 0.414               | 0.388 ± 0.232                | ~1.27x       |
| 100,000 | 4.057 ± 4.611               | 4.644 ± 8.174                | ~0.87x       |

##### Operation `iterate`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.043 ± 0.077               | 0.022 ± 0.008                | ~2.00x       |
| 1000    | 0.297 ± 0.171               | 0.192 ± 0.480                | ~1.54x       |
| 10,000  | 2.709 ± 1.546               | 0.895 ± 0.414                | ~3.03x       |
| 100,000 | 29.700 ± 18.431             | 8.772 ± 7.452                | ~3.39x       |

##### Operation `sort`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 1.129 ± 0.094               | 0.193 ± 0.022                | ~5.84x       |
| 1000    | 14.979 ± 0.583              | 2.320 ± 0.286                | ~6.46x       |
| 10,000  | 659.585 ± 37.009            | 26.327 ± 2.696               | ~25.05x      |
| 100,000 | 8690.179 ± 441.310          | 418.392 ± 29.748             | ~20.77x      |

##### Operation `clear`

| Size    | java.util.ArrayList (µs/op) | Eclipse IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|------------------------------|--------------|
| 100     | 0.048 ± 0.015               | 0.019 ± 0.004                | ~2.46x       |
| 1000    | 0.299 ± 0.031               | 0.109 ± 0.084                | ~2.75x       |
| 10,000  | 2.299 ± 0.450               | 0.345 ± 0.483                | ~6.67x       |
| 100,000 | 24.081 ± 21.125             | 3.116 ± 7.070                | ~7.73x       |

##### Observations

- **add**: `Eclipse IntArrayList` is **2.38x to 7.51x faster** at all sizes, with the largest gain at 100,000 elements.
- **get**: Mixed results; `Eclipse IntArrayList` is faster at 10,000 (up to 1.00x) and `java.util.ArrayList` is faster at 100, 1,000, 100,000 (up to 1.04x).
- **contains (hit)**: `Eclipse IntArrayList` is **1.86x to 2.85x faster** at all sizes, with the largest gain at 10,000 elements.
- **contains (miss)**: `Eclipse IntArrayList` is **2.91x to 5.90x faster** at all sizes, with the largest gain at 100,000 elements.
- **indexOf (hit)**: `Eclipse IntArrayList` is **1.75x to 2.98x faster** at all sizes, with the largest gain at 10,000 elements.
- **indexOf (miss)**: `Eclipse IntArrayList` is **3.59x to 5.59x faster** at all sizes, with the largest gain at 100,000 elements.
- **set (middle)**: Mixed results; `Eclipse IntArrayList` is faster at 100, 1,000, 10,000 (up to 1.21x) and `java.util.ArrayList` is faster at 100,000 (up to 1.83x).
- **insert at zero**: Mixed results; `Eclipse IntArrayList` is faster at 100, 1,000 (up to 1.41x) and `java.util.ArrayList` is faster at 10,000, 100,000 (up to 1.58x).
- **insert at middle**: Mixed results; `Eclipse IntArrayList` is faster at 100, 1,000, 100,000 (up to 1.70x) and `java.util.ArrayList` is faster at 10,000 (up to 1.01x).
- **remove (end)**: `Eclipse IntArrayList` is **1.27x to 3.62x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove at zero**: Mixed results; `Eclipse IntArrayList` is faster at 1,000, 10,000 (up to 1.52x) and `java.util.ArrayList` is faster at 100, 100,000 (up to 1.08x).
- **remove at middle**: Mixed results; `Eclipse IntArrayList` is faster at 100, 1,000, 10,000 (up to 1.50x) and `java.util.ArrayList` is faster at 100,000 (up to 1.14x).
- **iterate**: `Eclipse IntArrayList` is **1.54x to 3.39x faster** at all sizes, with the largest gain at 100,000 elements.
- **sort**: `Eclipse IntArrayList` is **5.84x to 25.05x faster** at all sizes, with the largest gain at 10,000 elements.
- **clear**: `Eclipse IntArrayList` is **2.46x to 7.73x faster** at all sizes, with the largest gain at 100,000 elements.

#### HashMap vs MutableIntIntMap

The tables below present the benchmark results comparing `java.util.HashMap<Integer, Integer>` and `org.eclipse.collections.impl.map.mutable.primitive.IntIntHashMap` for the `put`, `get` (hit/miss), `containsKey` (hit/miss), `putExisting`, `putAll`, `remove`, `iterate` over keys, values and entries, and `clear` operations.

##### Operation `put`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.799 ± 0.871             | 0.464 ± 0.792                 | ~1.72x       |
| 1000    | 9.638 ± 17.653            | 3.294 ± 2.752                 | ~2.93x       |
| 10,000  | 99.617 ± 167.151          | 37.662 ± 67.288               | ~2.65x       |
| 100,000 | 3572.272 ± 5120.193       | 582.548 ± 1545.534            | ~6.13x       |

##### Operation `get (hit)`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.575 ± 0.253             | 0.528 ± 0.216                 | ~1.09x       |
| 1000    | 6.032 ± 2.054             | 4.293 ± 0.071                 | ~1.41x       |
| 10,000  | 69.748 ± 38.424           | 40.965 ± 0.831                | ~1.70x       |
| 100,000 | 2433.835 ± 3056.152       | 468.123 ± 76.486              | ~5.20x       |

##### Operation `get (miss)`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.229 ± 0.196             | 0.071 ± 0.065                 | ~3.23x       |
| 1000    | 3.018 ± 6.306             | 0.525 ± 0.054                 | ~5.75x       |
| 10,000  | 20.610 ± 27.768           | 4.242 ± 0.312                 | ~4.86x       |
| 100,000 | 600.931 ± 1358.895        | 44.435 ± 10.430               | ~13.52x      |

##### Operation `containsKey (hit)`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.587 ± 0.271             | 0.530 ± 0.193                 | ~1.11x       |
| 1000    | 5.881 ± 2.495             | 4.044 ± 0.339                 | ~1.45x       |
| 10,000  | 71.011 ± 86.438           | 39.760 ± 2.848                | ~1.79x       |
| 100,000 | 2259.022 ± 2021.827       | 433.229 ± 133.263             | ~5.21x       |

##### Operation `containsKey (miss)`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.220 ± 0.078             | 0.074 ± 0.082                 | ~2.97x       |
| 1000    | 2.390 ± 4.238             | 0.532 ± 0.083                 | ~4.49x       |
| 10,000  | 22.300 ± 24.462           | 4.219 ± 0.115                 | ~5.29x       |
| 100,000 | 650.782 ± 1613.919        | 45.028 ± 18.698               | ~14.45x      |

##### Operation `putExisting`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.459 ± 0.036             | 0.295 ± 0.609                 | ~1.56x       |
| 1000    | 6.875 ± 4.251             | 1.000 ± 0.145                 | ~6.87x       |
| 10,000  | 71.282 ± 43.238           | 9.180 ± 0.766                 | ~7.76x       |
| 100,000 | 1610.525 ± 2905.953       | 92.482 ± 22.399               | ~17.41x      |

##### Operation `putAll`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.928 ± 0.924             | 0.421 ± 0.562                 | ~2.20x       |
| 1000    | 8.367 ± 8.262             | 2.585 ± 2.673                 | ~3.24x       |
| 10,000  | 83.627 ± 28.841           | 36.477 ± 65.953               | ~2.29x       |
| 100,000 | 2759.627 ± 4014.595       | 602.557 ± 1738.698            | ~4.58x       |

##### Operation `remove`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.201 ± 0.095             | 0.209 ± 0.107                 | ~0.96x       |
| 1000    | 3.025 ± 3.002             | 1.157 ± 0.108                 | ~2.61x       |
| 10,000  | 33.837 ± 25.219           | 10.870 ± 0.468                | ~3.11x       |
| 100,000 | 821.821 ± 1307.852        | 106.424 ± 15.958              | ~7.72x       |

##### Operation `iterate`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.188 ± 0.178             | 0.096 ± 0.130                 | ~1.96x       |
| 1000    | 1.203 ± 0.093             | 0.423 ± 0.130                 | ~2.85x       |
| 10,000  | 12.008 ± 0.761            | 6.719 ± 0.397                 | ~1.79x       |
| 100,000 | 153.909 ± 90.746          | 66.010 ± 17.039               | ~2.33x       |

##### Operation `keySet iterate`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.149 ± 0.150             | 0.132 ± 0.181                 | ~1.12x       |
| 1000    | 1.012 ± 0.218             | 0.530 ± 0.050                 | ~1.91x       |
| 10,000  | 10.249 ± 2.890            | 6.407 ± 0.554                 | ~1.60x       |
| 100,000 | 286.991 ± 180.637         | 69.684 ± 12.646               | ~4.12x       |

##### Operation `values iterate`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.148 ± 0.166             | 0.153 ± 0.225                 | ~0.96x       |
| 1000    | 1.019 ± 0.202             | 0.722 ± 0.135                 | ~1.41x       |
| 10,000  | 10.812 ± 3.260            | 7.405 ± 0.269                 | ~1.46x       |
| 100,000 | 262.585 ± 225.426         | 74.516 ± 23.257               | ~3.52x       |

##### Operation `entrySet iterate`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.211 ± 0.194             | 0.099 ± 0.163                 | ~2.13x       |
| 1000    | 1.359 ± 0.190             | 0.445 ± 0.109                 | ~3.05x       |
| 10,000  | 14.041 ± 2.701            | 4.733 ± 0.487                 | ~2.97x       |
| 100,000 | 466.107 ± 335.119         | 49.856 ± 20.225               | ~9.35x       |

##### Operation `clear`

| Size    | java.util.HashMap (µs/op) | Eclipse IntIntHashMap (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------------|--------------|
| 100     | 0.160 ± 0.151             | 0.117 ± 0.101                 | ~1.37x       |
| 1000    | 0.770 ± 0.291             | 0.184 ± 0.090                 | ~4.20x       |
| 10,000  | 4.392 ± 0.898             | 2.377 ± 0.720                 | ~1.85x       |
| 100,000 | 64.463 ± 27.816           | 30.360 ± 35.745               | ~2.12x       |

##### Observations

- **put**: `Eclipse IntIntHashMap` is **1.72x to 6.13x faster** at all sizes, with the largest gain at 100,000 elements.
- **get (hit)**: `Eclipse IntIntHashMap` is **1.09x to 5.20x faster** at all sizes, with the largest gain at 100,000 elements.
- **get (miss)**: `Eclipse IntIntHashMap` is **3.23x to 13.52x faster** at all sizes, with the largest gain at 100,000 elements.
- **containsKey (hit)**: `Eclipse IntIntHashMap` is **1.11x to 5.21x faster** at all sizes, with the largest gain at 100,000 elements.
- **containsKey (miss)**: `Eclipse IntIntHashMap` is **2.97x to 14.45x faster** at all sizes, with the largest gain at 100,000 elements.
- **putExisting**: `Eclipse IntIntHashMap` is **1.56x to 17.41x faster** at all sizes, with the largest gain at 100,000 elements.
- **putAll**: `Eclipse IntIntHashMap` is **2.20x to 4.58x faster** at all sizes, with the largest gain at 100,000 elements.
- **remove**: Mixed results; `Eclipse IntIntHashMap` is faster at 1,000, 10,000, 100,000 (up to 7.72x) and `java.util.HashMap` is faster at 100 (up to 1.04x).
- **iterate**: `Eclipse IntIntHashMap` is **1.79x to 2.85x faster** at all sizes, with the largest gain at 1,000 elements.
- **keySet iterate**: `Eclipse IntIntHashMap` is **1.12x to 4.12x faster** at all sizes, with the largest gain at 100,000 elements.
- **values iterate**: Mixed results; `Eclipse IntIntHashMap` is faster at 1,000, 10,000, 100,000 (up to 3.52x) and `java.util.HashMap` is faster at 100 (up to 1.04x).
- **entrySet iterate**: `Eclipse IntIntHashMap` is **2.13x to 9.35x faster** at all sizes, with the largest gain at 100,000 elements.
- **clear**: `Eclipse IntIntHashMap` is **1.37x to 4.20x faster** at all sizes, with the largest gain at 1,000 elements.

### HPPC

Times are in microseconds (µs/op), measured with JMH (2 warm-up iterations, 5 measurement iterations, 1 fork).

#### HashMap vs IntIntMap

The tables below present the benchmark results comparing `java.util.HashMap<Integer, Integer>` and `com.carrotsearch.hppc.IntIntMap` for the `put`, `get` (hit/miss), `containsKey` (hit/miss), `putExisting`, `putAll`, `remove`, `iterate` over keys, values and entries, and `clear` operations.

##### Operation `put`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.649 ± 0.403             | 0.341 ± 0.250          | ~1.90x       |
| 1000    | 7.635 ± 9.500             | 2.447 ± 2.936          | ~3.12x       |
| 10,000  | 77.777 ± 91.272           | 51.638 ± 22.962        | ~1.51x       |
| 100,000 | 1594.556 ± 2428.272       | 482.770 ± 373.943      | ~3.30x       |

##### Operation `get (hit)`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.459 ± 0.132             | 0.839 ± 0.145          | ~0.55x       |
| 1000    | 5.827 ± 1.428             | 6.791 ± 0.897          | ~0.86x       |
| 10,000  | 73.155 ± 31.970           | 78.813 ± 10.686        | ~0.93x       |
| 100,000 | 3785.788 ± 3310.189       | 694.731 ± 24.832       | ~5.45x       |

##### Operation `get (miss)`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.694 ± 0.178             | 1.095 ± 0.129          | ~0.63x       |
| 1000    | 5.196 ± 2.812             | 11.799 ± 2.182         | ~0.44x       |
| 10,000  | 78.608 ± 27.644           | 135.011 ± 2.716        | ~0.58x       |
| 100,000 | 1171.026 ± 3491.436       | 1091.716 ± 56.103      | ~1.07x       |

##### Operation `containsKey (hit)`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.166 ± 0.267             | 0.093 ± 0.045          | ~1.77x       |
| 1000    | 2.100 ± 1.412             | 0.747 ± 0.042          | ~2.81x       |
| 10,000  | 27.186 ± 23.385           | 35.940 ± 5.322         | ~0.76x       |
| 100,000 | 1177.636 ± 2481.819       | 259.640 ± 24.283       | ~4.54x       |

##### Operation `containsKey (miss)`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.261 ± 0.399             | 0.110 ± 0.036          | ~2.37x       |
| 1000    | 1.952 ± 3.119             | 0.976 ± 0.133          | ~2.00x       |
| 10,000  | 20.444 ± 28.025           | 75.233 ± 9.240         | ~0.27x       |
| 100,000 | 299.007 ± 500.916         | 617.893 ± 64.827       | ~0.48x       |

##### Operation `putExisting`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.350 ± 0.071             | 0.214 ± 0.040          | ~1.64x       |
| 1000    | 5.378 ± 3.362             | 3.748 ± 0.395          | ~1.43x       |
| 10,000  | 62.513 ± 42.238           | 47.928 ± 1.074         | ~1.30x       |
| 100,000 | 983.441 ± 1351.178        | 462.401 ± 87.194       | ~2.13x       |

##### Operation `putAll`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.872 ± 0.581             | 0.493 ± 0.250          | ~1.77x       |
| 1000    | 7.715 ± 3.474             | 8.831 ± 1.583          | ~0.87x       |
| 10,000  | 88.492 ± 63.950           | 123.312 ± 17.191       | ~0.72x       |
| 100,000 | 2616.982 ± 2822.626       | 1651.537 ± 466.893     | ~1.58x       |

##### Operation `remove`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.156 ± 0.041             | 0.301 ± 0.044          | ~0.52x       |
| 1000    | 2.692 ± 1.596             | 4.937 ± 0.234          | ~0.55x       |
| 10,000  | 34.468 ± 21.877           | 101.221 ± 8.485        | ~0.34x       |
| 100,000 | 938.512 ± 1034.953        | 1240.315 ± 285.493     | ~0.76x       |

##### Operation `iterate`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.162 ± 0.036             | 0.223 ± 0.038          | ~0.73x       |
| 1000    | 1.346 ± 0.274             | 7.232 ± 0.328          | ~0.19x       |
| 10,000  | 15.294 ± 4.287            | 71.857 ± 3.374         | ~0.21x       |
| 100,000 | 463.584 ± 184.010         | 1028.890 ± 29.207      | ~0.45x       |

##### Operation `keySet iterate`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.130 ± 0.040             | 0.200 ± 0.069          | ~0.65x       |
| 1000    | 1.001 ± 0.369             | 6.924 ± 0.603          | ~0.14x       |
| 10,000  | 12.201 ± 4.025            | 67.918 ± 5.828         | ~0.18x       |
| 100,000 | 384.111 ± 236.812         | 1010.736 ± 93.341      | ~0.38x       |

##### Operation `values iterate`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.130 ± 0.043             | 0.384 ± 0.048          | ~0.34x       |
| 1000    | 1.004 ± 0.425             | 7.099 ± 0.739          | ~0.14x       |
| 10,000  | 12.799 ± 3.852            | 73.374 ± 3.489         | ~0.17x       |
| 100,000 | 354.031 ± 177.091         | 1085.496 ± 72.078      | ~0.33x       |

##### Operation `entrySet iterate`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.161 ± 0.030             | 0.225 ± 0.056          | ~0.72x       |
| 1000    | 1.331 ± 0.424             | 7.079 ± 0.370          | ~0.19x       |
| 10,000  | 14.901 ± 1.629            | 71.381 ± 4.121         | ~0.21x       |
| 100,000 | 436.017 ± 127.131         | 1100.117 ± 500.672     | ~0.40x       |

##### Operation `clear`

| Size    | java.util.HashMap (µs/op) | HPPC IntIntMap (µs/op) | Gain (ratio) |
|---------|---------------------------|------------------------|--------------|
| 100     | 0.085 ± 0.054             | 0.029 ± 0.034          | ~2.91x       |
| 1000    | 0.540 ± 0.137             | 0.113 ± 0.099          | ~4.79x       |
| 10,000  | 4.032 ± 1.325             | 0.728 ± 1.114          | ~5.54x       |
| 100,000 | 59.129 ± 2.154            | 13.009 ± 2.939         | ~4.55x       |

##### Observations

- **put**: `HPPC IntIntMap` is **1.51x to 3.30x faster** at all sizes, with the largest gain at 100,000 elements.
- **get (hit)**: Mixed results; `HPPC IntIntMap` is faster at 100,000 (up to 5.45x) and `java.util.HashMap` is faster at 100, 1,000, 10,000 (up to 1.83x).
- **get (miss)**: Mixed results; `HPPC IntIntMap` is faster at 100,000 (up to 1.07x) and `java.util.HashMap` is faster at 100, 1,000, 10,000 (up to 2.27x).
- **containsKey (hit)**: Mixed results; `HPPC IntIntMap` is faster at 100, 1,000, 100,000 (up to 4.54x) and `java.util.HashMap` is faster at 10,000 (up to 1.32x).
- **containsKey (miss)**: Mixed results; `HPPC IntIntMap` is faster at 100, 1,000 (up to 2.37x) and `java.util.HashMap` is faster at 10,000, 100,000 (up to 3.68x).
- **putExisting**: `HPPC IntIntMap` is **1.30x to 2.13x faster** at all sizes, with the largest gain at 100,000 elements.
- **putAll**: Mixed results; `HPPC IntIntMap` is faster at 100, 100,000 (up to 1.77x) and `java.util.HashMap` is faster at 1,000, 10,000 (up to 1.39x).
- **remove**: `java.util.HashMap` is **1.32x to 2.94x faster** at all sizes, with the largest gain at 10,000 elements.
- **iterate**: `java.util.HashMap` is **1.38x to 5.37x faster** at all sizes, with the largest gain at 1,000 elements.
- **keySet iterate**: `java.util.HashMap` is **1.54x to 6.92x faster** at all sizes, with the largest gain at 1,000 elements.
- **values iterate**: `java.util.HashMap` is **2.95x to 7.07x faster** at all sizes, with the largest gain at 1,000 elements.
- **entrySet iterate**: `java.util.HashMap` is **1.40x to 5.32x faster** at all sizes, with the largest gain at 1,000 elements.
- **clear**: `HPPC IntIntMap` is **2.91x to 5.54x faster** at all sizes, with the largest gain at 10,000 elements.

#### ArrayList vs HPPC IntArrayList

The tables below present the benchmark results comparing `java.util.ArrayList<Integer>` and `com.carrotsearch.hppc.IntArrayList` for the `add`, `get`, `contains` (hit/miss), `indexOf` (hit/miss), `set`, insertions and deletions at the beginning and middle, `remove` at the end, `iterate`, `sort` and `clear` operations.

##### Operation `add`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.187 ± 0.119               | 0.108 ± 0.264             | ~1.73x       |
| 1000    | 5.400 ± 17.185              | 1.197 ± 3.859             | ~4.51x       |
| 10,000  | 41.061 ± 106.794            | 8.085 ± 18.697            | ~5.08x       |
| 100,000 | 374.524 ± 1001.302          | 84.533 ± 215.952          | ~4.43x       |

##### Operation `get`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.481 ± 0.184               | 0.473 ± 0.186             | ~1.02x       |
| 1000    | 3.818 ± 0.101               | 3.810 ± 0.129             | ~1.00x       |
| 10,000  | 37.755 ± 0.510              | 37.454 ± 0.709            | ~1.01x       |
| 100,000 | 380.198 ± 5.414             | 375.876 ± 7.259           | ~1.01x       |

##### Operation `contains (hit)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.014 ± 0.000               | 0.006 ± 0.000             | ~2.20x       |
| 1000    | 0.136 ± 0.005               | 0.062 ± 0.005             | ~2.20x       |
| 10,000  | 1.702 ± 0.132               | 0.574 ± 0.010             | ~2.97x       |
| 100,000 | 16.733 ± 8.541              | 5.854 ± 1.170             | ~2.86x       |

##### Operation `contains (miss)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.027 ± 0.001               | 0.007 ± 0.000             | ~3.62x       |
| 1000    | 0.260 ± 0.012               | 0.070 ± 0.002             | ~3.72x       |
| 10,000  | 3.337 ± 0.312               | 0.702 ± 0.011             | ~4.76x       |
| 100,000 | 38.918 ± 30.254             | 7.007 ± 0.262             | ~5.55x       |

##### Operation `indexOf (hit)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.013 ± 0.002               | 0.008 ± 0.000             | ~1.67x       |
| 1000    | 0.134 ± 0.004               | 0.063 ± 0.002             | ~2.15x       |
| 10,000  | 1.718 ± 0.186               | 0.575 ± 0.014             | ~2.99x       |
| 100,000 | 14.289 ± 1.690              | 5.550 ± 0.201             | ~2.57x       |

##### Operation `indexOf (miss)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.027 ± 0.000               | 0.007 ± 0.000             | ~3.60x       |
| 1000    | 0.260 ± 0.009               | 0.070 ± 0.001             | ~3.73x       |
| 10,000  | 3.528 ± 0.022               | 0.704 ± 0.007             | ~5.01x       |
| 100,000 | 39.577 ± 12.781             | 6.968 ± 0.132             | ~5.68x       |

##### Operation `set (middle)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.019 ± 0.006               | 0.018 ± 0.003             | ~1.05x       |
| 1000    | 0.057 ± 0.037               | 0.066 ± 0.140             | ~0.86x       |
| 10,000  | 0.239 ± 0.244               | 0.258 ± 0.875             | ~0.93x       |
| 100,000 | 2.080 ± 9.726               | 1.694 ± 8.689             | ~1.23x       |

##### Operation `insert at zero`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.099 ± 0.126               | 0.071 ± 0.070             | ~1.39x       |
| 1000    | 0.720 ± 1.946               | 0.782 ± 3.052             | ~0.92x       |
| 10,000  | 9.911 ± 27.135              | 6.258 ± 10.535            | ~1.58x       |
| 100,000 | 79.237 ± 221.281            | 81.076 ± 319.194          | ~0.98x       |

##### Operation `insert at middle`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.144 ± 0.454               | 0.075 ± 0.087             | ~1.93x       |
| 1000    | 1.450 ± 6.889               | 0.906 ± 4.123             | ~1.60x       |
| 10,000  | 8.446 ± 20.963              | 5.867 ± 14.313            | ~1.44x       |
| 100,000 | 113.940 ± 492.095           | 60.541 ± 149.072          | ~1.88x       |

##### Operation `remove (end)`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.080 ± 0.127               | 0.085 ± 0.026             | ~0.93x       |
| 1000    | 1.333 ± 0.081               | 0.791 ± 0.043             | ~1.68x       |
| 10,000  | 13.167 ± 0.718              | 7.658 ± 0.510             | ~1.72x       |
| 100,000 | 130.025 ± 4.757             | 74.550 ± 5.536            | ~1.74x       |

##### Operation `remove at zero`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.026 ± 0.004               | 0.022 ± 0.004             | ~1.18x       |
| 1000    | 0.122 ± 0.300               | 0.079 ± 0.041             | ~1.55x       |
| 10,000  | 0.674 ± 0.434               | 0.549 ± 0.942             | ~1.23x       |
| 100,000 | 10.006 ± 18.417             | 8.177 ± 6.060             | ~1.22x       |

##### Operation `remove at middle`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.026 ± 0.008               | 0.022 ± 0.005             | ~1.19x       |
| 1000    | 0.129 ± 0.255               | 0.076 ± 0.085             | ~1.70x       |
| 10,000  | 0.536 ± 1.354               | 0.325 ± 0.425             | ~1.65x       |
| 100,000 | 5.568 ± 7.894               | 5.055 ± 12.999            | ~1.10x       |

##### Operation `iterate`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.038 ± 0.041               | 0.070 ± 0.051             | ~0.55x       |
| 1000    | 0.301 ± 0.218               | 1.530 ± 0.268             | ~0.20x       |
| 10,000  | 3.127 ± 1.471               | 14.237 ± 0.241            | ~0.22x       |
| 100,000 | 40.085 ± 60.940             | 130.967 ± 8.487           | ~0.31x       |

##### Operation `sort`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 1.132 ± 0.069               | 0.166 ± 0.020             | ~6.84x       |
| 1000    | 19.315 ± 0.348              | 2.261 ± 0.350             | ~8.54x       |
| 10,000  | 635.056 ± 71.621            | 25.982 ± 1.435            | ~24.44x      |
| 100,000 | 8668.254 ± 1157.147         | 431.819 ± 85.568          | ~20.07x      |

##### Operation `clear`

| Size    | java.util.ArrayList (µs/op) | HPPC IntArrayList (µs/op) | Gain (ratio) |
|---------|-----------------------------|---------------------------|--------------|
| 100     | 0.036 ± 0.004               | 0.019 ± 0.003             | ~1.90x       |
| 1000    | 0.274 ± 0.068               | 0.089 ± 0.126             | ~3.09x       |
| 10,000  | 2.323 ± 0.673               | 0.324 ± 0.375             | ~7.18x       |
| 100,000 | 22.126 ± 7.425              | 3.329 ± 7.901             | ~6.65x       |

##### Observations

- **add**: `HPPC IntArrayList` is **1.73x to 5.08x faster** at all sizes, with the largest gain at 10,000 elements.
- **get**: `HPPC IntArrayList` is **1.00x to 1.02x faster** at all sizes, with the largest gain at 100 elements.
- **contains (hit)**: `HPPC IntArrayList` is **2.20x to 2.97x faster** at all sizes, with the largest gain at 10,000 elements.
- **contains (miss)**: `HPPC IntArrayList` is **3.62x to 5.55x faster** at all sizes, with the largest gain at 100,000 elements.
- **indexOf (hit)**: `HPPC IntArrayList` is **1.67x to 2.99x faster** at all sizes, with the largest gain at 10,000 elements.
- **indexOf (miss)**: `HPPC IntArrayList` is **3.60x to 5.68x faster** at all sizes, with the largest gain at 100,000 elements.
- **set (middle)**: Mixed results; `HPPC IntArrayList` is faster at 100, 100,000 (up to 1.23x) and `java.util.ArrayList` is faster at 1,000, 10,000 (up to 1.16x).
- **insert at zero**: Mixed results; `HPPC IntArrayList` is faster at 100, 10,000 (up to 1.58x) and `java.util.ArrayList` is faster at 1,000, 100,000 (up to 1.09x).
- **insert at middle**: `HPPC IntArrayList` is **1.44x to 1.93x faster** at all sizes, with the largest gain at 100 elements.
- **remove (end)**: Mixed results; `HPPC IntArrayList` is faster at 1,000, 10,000, 100,000 (up to 1.74x) and `java.util.ArrayList` is faster at 100 (up to 1.07x).
- **remove at zero**: `HPPC IntArrayList` is **1.18x to 1.55x faster** at all sizes, with the largest gain at 1,000 elements.
- **remove at middle**: `HPPC IntArrayList` is **1.10x to 1.70x faster** at all sizes, with the largest gain at 1,000 elements.
- **iterate**: `java.util.ArrayList` is **1.83x to 5.09x faster** at all sizes, with the largest gain at 1,000 elements.
- **sort**: `HPPC IntArrayList` is **6.84x to 24.44x faster** at all sizes, with the largest gain at 10,000 elements.
- **clear**: `HPPC IntArrayList` is **1.90x to 7.18x faster** at all sizes, with the largest gain at 10,000 elements.

#### HashSet vs HPPC IntHashSet

The tables below present the benchmark results comparing `java.util.HashSet<Integer>` and `com.carrotsearch.hppc.IntHashSet` for the `add`, `contains` (hit/miss), `remove`, `iterate`, `addAll`, `removeAll` and `clear` operations.

##### Operation `add`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.717 ± 0.656             | 0.180 ± 0.149           | ~3.97x       |
| 1000    | 6.545 ± 5.320             | 1.299 ± 0.880           | ~5.04x       |
| 10,000  | 71.664 ± 103.847          | 30.565 ± 8.725          | ~2.34x       |
| 100,000 | 2103.249 ± 2892.274       | 573.176 ± 2103.585      | ~3.67x       |

##### Operation `contains (hit)`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.139 ± 0.041             | 0.092 ± 0.054           | ~1.51x       |
| 1000    | 2.300 ± 1.760             | 0.762 ± 0.038           | ~3.02x       |
| 10,000  | 28.973 ± 22.910           | 34.337 ± 1.513          | ~0.84x       |
| 100,000 | 836.732 ± 778.142         | 269.231 ± 19.168        | ~3.11x       |

##### Operation `contains (miss)`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.250 ± 0.342             | 0.106 ± 0.046           | ~2.34x       |
| 1000    | 2.000 ± 1.601             | 1.062 ± 0.198           | ~1.88x       |
| 10,000  | 21.291 ± 25.067           | 79.605 ± 4.124          | ~0.27x       |
| 100,000 | 631.463 ± 2164.354        | 593.856 ± 22.724        | ~1.06x       |

##### Operation `remove`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.166 ± 0.033             | 0.284 ± 0.095           | ~0.58x       |
| 1000    | 3.441 ± 3.051             | 4.720 ± 0.575           | ~0.73x       |
| 10,000  | 39.230 ± 48.400           | 90.012 ± 4.491          | ~0.44x       |
| 100,000 | 702.486 ± 1573.198        | 806.327 ± 169.815       | ~0.87x       |

##### Operation `iterate`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.213 ± 0.052             | 0.357 ± 0.156           | ~0.60x       |
| 1000    | 3.002 ± 0.486             | 7.045 ± 0.540           | ~0.43x       |
| 10,000  | 26.861 ± 1.194            | 71.390 ± 17.428         | ~0.38x       |
| 100,000 | 449.599 ± 145.213         | 1007.106 ± 13.875       | ~0.45x       |

##### Operation `addAll`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.979 ± 0.530             | 0.476 ± 0.677           | ~2.06x       |
| 1000    | 8.910 ± 2.086             | 7.412 ± 0.893           | ~1.20x       |
| 10,000  | 82.209 ± 46.190           | 113.924 ± 9.901         | ~0.72x       |
| 100,000 | 2224.705 ± 3119.956       | 1448.252 ± 490.922      | ~1.54x       |

##### Operation `removeAll`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.277 ± 0.123             | 0.327 ± 0.204           | ~0.85x       |
| 1000    | 3.874 ± 0.565             | 3.259 ± 0.774           | ~1.19x       |
| 10,000  | 36.326 ± 5.445            | 92.142 ± 6.336          | ~0.39x       |
| 100,000 | 636.572 ± 250.235         | 860.910 ± 25.199        | ~0.74x       |

##### Operation `clear`

| Size    | java.util.HashSet (µs/op) | HPPC IntHashSet (µs/op) | Gain (ratio) |
|---------|---------------------------|-------------------------|--------------|
| 100     | 0.084 ± 0.059             | 0.028 ± 0.041           | ~3.02x       |
| 1000    | 0.537 ± 0.093             | 0.099 ± 0.050           | ~5.42x       |
| 10,000  | 4.062 ± 1.403             | 0.553 ± 0.135           | ~7.34x       |
| 100,000 | 62.068 ± 4.873            | 13.633 ± 15.886         | ~4.55x       |

##### Observations

- **add**: `HPPC IntHashSet` is **2.34x to 5.04x faster** at all sizes, with the largest gain at 1,000 elements.
- **contains (hit)**: Mixed results; `HPPC IntHashSet` is faster at 100, 1,000, 100,000 (up to 3.11x) and `java.util.HashSet` is faster at 10,000 (up to 1.19x).
- **contains (miss)**: Mixed results; `HPPC IntHashSet` is faster at 100, 1,000, 100,000 (up to 2.34x) and `java.util.HashSet` is faster at 10,000 (up to 3.74x).
- **remove**: `java.util.HashSet` is **1.15x to 2.29x faster** at all sizes, with the largest gain at 10,000 elements.
- **iterate**: `java.util.HashSet` is **1.68x to 2.66x faster** at all sizes, with the largest gain at 10,000 elements.
- **addAll**: Mixed results; `HPPC IntHashSet` is faster at 100, 1,000, 100,000 (up to 2.06x) and `java.util.HashSet` is faster at 10,000 (up to 1.39x).
- **removeAll**: Mixed results; `HPPC IntHashSet` is faster at 1,000 (up to 1.19x) and `java.util.HashSet` is faster at 100, 10,000, 100,000 (up to 2.54x).
- **clear**: `HPPC IntHashSet` is **3.02x to 7.34x faster** at all sizes, with the largest gain at 10,000 elements.
