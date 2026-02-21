package com.hogwai.hppc;

import com.carrotsearch.hppc.IntHashSet;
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
        HashSet<Integer> set = new HashSet<>(javaHashSet);
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void hppcIntHashSetRemove(Blackhole blackhole) {
        IntHashSet set = new IntHashSet(size);
        for (var c = hppcIntHashSet.iterator(); c.hasNext(); ) {
            set.add(c.next().value);
        }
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
    public void hppcIntHashSetIterate(Blackhole blackhole) {
        for (var c = hppcIntHashSet.iterator(); c.hasNext(); ) {
            blackhole.consume(c.next().value);
        }
    }
}
