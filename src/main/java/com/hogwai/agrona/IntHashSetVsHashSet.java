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

    private static final float LOAD_FACTOR = 0.65f;

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashSet<Integer> javaHashSet;
    private IntHashSet agronaIntHashSet;
    private HashSet<Integer> javaHashSetWork;
    private IntHashSet agronaIntHashSetWork;
    private int[] data;

    private static int capacityFor(int size) {
        return (int) Math.ceil(size / LOAD_FACTOR);
    }

    @Setup
    public void setup() {
        javaHashSet = HashSet.newHashSet(size);
        agronaIntHashSet = new IntHashSet(capacityFor(size));
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashSet.add(i);
            agronaIntHashSet.add(i);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashSetWork = new HashSet<>(javaHashSet);
        agronaIntHashSetWork = new IntHashSet(capacityFor(size));
        agronaIntHashSet.forEachInt(agronaIntHashSetWork::add);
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
        IntHashSet set = new IntHashSet(capacityFor(size));
        for (int i = 0; i < size; i++) {
            set.add(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetAddAll(Blackhole blackhole) {
        HashSet<Integer> set = HashSet.newHashSet(size);
        set.addAll(javaHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetAddAll(Blackhole blackhole) {
        IntHashSet set = new IntHashSet(capacityFor(size));
        set.addAll(agronaIntHashSet);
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
    public void javaHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashSet.contains(size + i));
        }
    }

    @Benchmark
    public void agronaIntHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaIntHashSet.contains(size + i));
        }
    }

    @Benchmark
    public void javaHashSetRemove(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetWork;
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetRemove(Blackhole blackhole) {
        IntHashSet set = agronaIntHashSetWork;
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetRemoveIf(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetWork;
        set.removeIf(v -> v % 2 == 0);
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetRemoveIf(Blackhole blackhole) {
        IntHashSet set = agronaIntHashSetWork;
        set.removeIfInt(v -> v % 2 == 0);
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetClear(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetWork;
        set.clear();
        blackhole.consume(set);
    }

    @Benchmark
    public void agronaIntHashSetClear(Blackhole blackhole) {
        IntHashSet set = agronaIntHashSetWork;
        set.clear();
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetIterate(Blackhole blackhole) {
        javaHashSet.forEach(blackhole::consume);
    }

    @Benchmark
    public void agronaIntHashSetIterate(Blackhole blackhole) {
        agronaIntHashSet.forEachInt(blackhole::consume);
    }
}
