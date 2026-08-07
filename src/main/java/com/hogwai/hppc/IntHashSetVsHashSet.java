package com.hogwai.hppc;

import com.carrotsearch.hppc.IntHashSet;
import com.carrotsearch.hppc.cursors.IntCursor;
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
    private IntHashSet hppcIntHashSet;
    private int[] data;
    private HashSet<Integer> javaHashSetRemoveWork;
    private IntHashSet hppcIntHashSetRemoveWork;
    private HashSet<Integer> javaHashSetRemoveIfWork;
    private IntHashSet hppcIntHashSetRemoveAllWork;
    private HashSet<Integer> javaHashSetClearWork;
    private IntHashSet hppcIntHashSetClearWork;

    @Setup
    public void setup() {
        javaHashSet = HashSet.newHashSet(size);
        hppcIntHashSet = new IntHashSet(size);
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashSet.add(i);
            hppcIntHashSet.add(i);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashSetRemoveWork = new HashSet<>(javaHashSet);
        hppcIntHashSetRemoveWork = new IntHashSet(size);
        hppcIntHashSetRemoveWork.addAll(hppcIntHashSet);

        javaHashSetRemoveIfWork = new HashSet<>(javaHashSet);
        hppcIntHashSetRemoveAllWork = new IntHashSet(size);
        hppcIntHashSetRemoveAllWork.addAll(hppcIntHashSet);

        javaHashSetClearWork = new HashSet<>(javaHashSet);
        hppcIntHashSetClearWork = new IntHashSet(size);
        hppcIntHashSetClearWork.addAll(hppcIntHashSet);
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
    public void hppcIntHashSetAdd(Blackhole blackhole) {
        IntHashSet set = new IntHashSet(size);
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
    public void hppcIntHashSetContains(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntHashSet.contains(data[i]));
        }
    }

    @Benchmark
    public void javaHashSetRemove(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            javaHashSetRemoveWork.remove(data[i]);
        }
        blackhole.consume(javaHashSetRemoveWork);
    }

    @Benchmark
    public void hppcIntHashSetRemove(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            hppcIntHashSetRemoveWork.remove(data[i]);
        }
        blackhole.consume(hppcIntHashSetRemoveWork);
    }

    @Benchmark
    public void javaHashSetIterate(Blackhole blackhole) {
        javaHashSet.forEach(blackhole::consume);
    }

    @Benchmark
    public void hppcIntHashSetIterate(Blackhole blackhole) {
        for (IntCursor intCursor : hppcIntHashSet) {
            blackhole.consume(intCursor.value);
        }
    }

    @Benchmark
    public void javaHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashSet.contains(data[i] + size));
        }
    }

    @Benchmark
    public void hppcIntHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntHashSet.contains(data[i] + size));
        }
    }

    @Benchmark
    public void javaHashSetAddAll(Blackhole blackhole) {
        HashSet<Integer> set = HashSet.newHashSet(size);
        set.addAll(javaHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void hppcIntHashSetAddAll(Blackhole blackhole) {
        IntHashSet set = new IntHashSet(size);
        set.addAll(hppcIntHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetRemoveIf(Blackhole blackhole) {
        javaHashSetRemoveIfWork.removeIf(v -> (v & 1) == 0);
        blackhole.consume(javaHashSetRemoveIfWork);
    }

    @Benchmark
    public void hppcIntHashSetRemoveAll(Blackhole blackhole) {
        hppcIntHashSetRemoveAllWork.removeAll(v -> (v & 1) == 0);
        blackhole.consume(hppcIntHashSetRemoveAllWork);
    }

    @Benchmark
    public void javaHashSetClear(Blackhole blackhole) {
        javaHashSetClearWork.clear();
        blackhole.consume(javaHashSetClearWork);
    }

    @Benchmark
    public void hppcIntHashSetClear(Blackhole blackhole) {
        hppcIntHashSetClearWork.clear();
        blackhole.consume(hppcIntHashSetClearWork);
    }
}
