package com.hogwai.agrona;

import org.agrona.collections.IntHashSet;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class IntHashSetVsHashSet {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashSet<Integer> javaHashSet;
    private IntHashSet agronaIntHashSet;
    private int[] data;

    @Setup
    public void setup() {
        javaHashSet = HashSet.newHashSet(size);
        agronaIntHashSet = new IntHashSet();
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashSet.add(i);
            agronaIntHashSet.add(i);
        }
    }

    @Benchmark
    public void javaHashSetAdd(Blackhole blackhole) {
        HashSet<Integer> set = HashSet.newHashSet(size);
        for (int i = 0; i < size; i++) {
            set.add(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetAdd(Blackhole blackhole) {
        IntHashSet set = new IntHashSet();
        for (int i = 0; i < size; i++) {
            set.add(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetContains(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashSet.contains(data[i]));
        }
    }

    @Benchmark
    public void agronaIntHashSetContains(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaIntHashSet.contains(data[i]));
        }
    }

    @Benchmark
    public void javaHashSetRemove(Blackhole blackhole) {
        HashSet<Integer> set = new HashSet<>(javaHashSet);
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetRemove(Blackhole blackhole) {
        IntHashSet set = new IntHashSet();
        agronaIntHashSet.forEach(set::add);
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetIterate(Blackhole blackhole) {
        javaHashSet.forEach(blackhole::consume);
    }

    @Benchmark
    public void agronaIntHashSetIterate(Blackhole blackhole) {
        agronaIntHashSet.forEach(blackhole::consume);
    }
}
