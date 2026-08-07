package com.hogwai.eclipsecollections;

import org.eclipse.collections.api.set.primitive.MutableIntSet;
import org.eclipse.collections.impl.factory.primitive.IntSets;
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
public class MutableIntSetVsHashSet {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashSet<Integer> javaHashSet;
    private MutableIntSet eclipseIntHashSet;
    private int[] data;

    private HashSet<Integer> javaRemoveWork;
    private MutableIntSet eclipseRemoveWork;
    private HashSet<Integer> javaRemoveIfWork;
    private MutableIntSet eclipseRemoveIfWork;
    private HashSet<Integer> javaClearWork;
    private MutableIntSet eclipseClearWork;

    @Setup
    public void setup() {
        javaHashSet = HashSet.newHashSet(size);
        eclipseIntHashSet = IntSets.mutable.withInitialCapacity(size);
        data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashSet.add(i);
            eclipseIntHashSet.add(i);
        }
    }

    @Setup(Level.Invocation)
    public void invocationSetup() {
        javaRemoveWork = new HashSet<>(javaHashSet);
        eclipseRemoveWork = IntSets.mutable.withAll(eclipseIntHashSet);
        javaRemoveIfWork = new HashSet<>(javaHashSet);
        eclipseRemoveIfWork = IntSets.mutable.withAll(eclipseIntHashSet);
        javaClearWork = new HashSet<>(javaHashSet);
        eclipseClearWork = IntSets.mutable.withAll(eclipseIntHashSet);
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
    public void eclipseIntHashSetAdd(Blackhole blackhole) {
        MutableIntSet set = IntSets.mutable.withInitialCapacity(size);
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
    public void eclipseIntHashSetContains(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntHashSet.contains(data[i]));
        }
    }

    @Benchmark
    public void javaHashSetRemove(Blackhole blackhole) {
        HashSet<Integer> set = javaRemoveWork;
        for (int i = 0; i < size; i++) {
            set.remove(data[i]);
        }
        blackhole.consume(set);
    }

    @Benchmark
    public void eclipseIntHashSetRemove(Blackhole blackhole) {
        MutableIntSet set = eclipseRemoveWork;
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
    public void eclipseIntHashSetIterate(Blackhole blackhole) {
        eclipseIntHashSet.forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashSet.contains(size + i));
        }
    }

    @Benchmark
    public void eclipseIntHashSetContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntHashSet.contains(size + i));
        }
    }

    @Benchmark
    public void javaHashSetAddAll(Blackhole blackhole) {
        HashSet<Integer> set = HashSet.newHashSet(size);
        set.addAll(javaHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void eclipseIntHashSetAddAll(Blackhole blackhole) {
        MutableIntSet set = IntSets.mutable.withInitialCapacity(size);
        set.addAll(eclipseIntHashSet);
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetRemoveIf(Blackhole blackhole) {
        HashSet<Integer> set = javaRemoveIfWork;
        blackhole.consume(set.removeIf(v -> v % 2 == 0));
        blackhole.consume(set);
    }

    @Benchmark
    public void eclipseIntHashSetRemoveIf(Blackhole blackhole) {
        MutableIntSet set = eclipseRemoveIfWork;
        blackhole.consume(set.removeIf(v -> v % 2 == 0));
        blackhole.consume(set);
    }

    @Benchmark
    public void javaHashSetClear(Blackhole blackhole) {
        HashSet<Integer> set = javaClearWork;
        set.clear();
        blackhole.consume(set);
    }

    @Benchmark
    public void eclipseIntHashSetClear(Blackhole blackhole) {
        MutableIntSet set = eclipseClearWork;
        set.clear();
        blackhole.consume(set);
    }
}
