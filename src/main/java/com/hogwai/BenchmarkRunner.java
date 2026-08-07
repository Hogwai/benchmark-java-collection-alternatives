package com.hogwai;

import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.options.TimeValue;

public class BenchmarkRunner {

    static void main() throws Exception {
        Options options = new OptionsBuilder()
                .include("com.hogwai.*")
                .warmupIterations(2)
                .warmupTime(TimeValue.milliseconds(100))
                .measurementIterations(5)
                .measurementTime(TimeValue.milliseconds(100))
                .forks(2)
                .resultFormat(ResultFormatType.JSON)
                .result("results/benchmark-results-runner.json")
                .build();
        new Runner(options).run();
    }
}
