package com.hogwai.fastutil;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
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
public class IntSetVsHashSet {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashSet<Integer> javaHashSet;
    private IntSet fastUtilSet;
    private int[] data;
    private HashSet<Integer> javaHashSetRemoveIfWork;
    private IntSet fastUtilSetRemoveIfWork;
    private HashSet<Integer> javaHashSetClearWork;
    private IntSet fastUtilSetClearWork;
    private HashSet<Integer> javaHashSetRemoveWork;
    private IntSet fastUtilSetRemoveWork;

    @Setup
    public void setup() {
        javaHashSet = HashSet.newHashSet(size);
        fastUtilSet = new IntOpenHashSet(size);
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashSet.add(i);
            fastUtilSet.add(i);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashSetRemoveIfWork = new HashSet<>(javaHashSet);
        fastUtilSetRemoveIfWork = new IntOpenHashSet(fastUtilSet);
        javaHashSetClearWork = new HashSet<>(javaHashSet);
        fastUtilSetClearWork = new IntOpenHashSet(fastUtilSet);
        javaHashSetRemoveWork = new HashSet<>(javaHashSet);
        fastUtilSetRemoveWork = new IntOpenHashSet(fastUtilSet);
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
    public void fastUtilSetAdd(Blackhole blackhole) {
        IntSet set = new IntOpenHashSet(size);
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
    public void fastUtilSetContains(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilSet.contains(data[i]));
        }
    }

    @Benchmark
    public void javaHashSetRemove(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetRemoveWork;
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void fastUtilSetRemove(Blackhole blackhole) {
        IntSet set = fastUtilSetRemoveWork;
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
    public void fastUtilSetIterate(Blackhole blackhole) {
        fastUtilSet.forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashSet.contains(data[i] + size));
        }
    }

    @Benchmark
    public void fastUtilSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilSet.contains(data[i] + size));
        }
    }

    @Benchmark
    public void javaHashSetAddAll(Blackhole blackhole) {
        HashSet<Integer> set = HashSet.newHashSet(size);
        set.addAll(javaHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void fastUtilSetAddAll(Blackhole blackhole) {
        IntSet set = new IntOpenHashSet(size);
        set.addAll(fastUtilSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetRemoveIf(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetRemoveIfWork;
        set.removeIf(v -> v % 2 == 0);
        blackhole.consume(set);
    }

    @Benchmark
    public void fastUtilSetRemoveIf(Blackhole blackhole) {
        IntSet set = fastUtilSetRemoveIfWork;
        set.removeIf(v -> v % 2 == 0);
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetClear(Blackhole blackhole) {
        HashSet<Integer> set = javaHashSetClearWork;
        set.clear();
        blackhole.consume(set);
    }

    @Benchmark
    public void fastUtilSetClear(Blackhole blackhole) {
        IntSet set = fastUtilSetClearWork;
        set.clear();
        blackhole.consume(set);
    }
}
