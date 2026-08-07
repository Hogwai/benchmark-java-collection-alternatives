package com.hogwai.agrona;

import org.agrona.collections.IntArrayList;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class IntArrayListVsArrayList {

    private static final int SEARCH_COUNT = 1024;

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private ArrayList<Integer> javaArrayList;
    private IntArrayList agronaIntArrayList;
    private ArrayList<Integer> javaArrayListWork;
    private IntArrayList agronaIntArrayListWork;
    private int[] data;
    private int[] lookupData;
    private Random random;

    @Setup(Level.Trial)
    public void setup() {
        javaArrayList = new ArrayList<>(size);
        agronaIntArrayList = new IntArrayList(size, Integer.MIN_VALUE);
        data = new int[size];
        lookupData = new int[SEARCH_COUNT];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaArrayList.add(i);
            agronaIntArrayList.add(i);
        }
        for (int i = 0; i < SEARCH_COUNT; i++) {
            lookupData[i] = (int) ((long) i * size / SEARCH_COUNT);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaArrayListWork = new ArrayList<>(javaArrayList);
        agronaIntArrayListWork = new IntArrayList(size, Integer.MIN_VALUE);
        agronaIntArrayList.forEachInt(agronaIntArrayListWork::addInt);
    }

    @Benchmark
    public void javaArrayListAdd(Blackhole blackhole) {
        ArrayList<Integer> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(data[i]);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListAdd(Blackhole blackhole) {
        IntArrayList list = new IntArrayList(size, Integer.MIN_VALUE);
        for (int i = 0; i < size; i++) {
            list.add(data[i]);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaArrayList.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void agronaIntArrayListGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaIntArrayList.getInt(random.nextInt(size)));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListContains(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.contains(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void agronaIntArrayListContains(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(agronaIntArrayList.containsInt(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.contains(lookupData[i] + size));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void agronaIntArrayListContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(agronaIntArrayList.containsInt(lookupData[i] + size));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListIndexOf(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.indexOf(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void agronaIntArrayListIndexOf(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(agronaIntArrayList.indexOf(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListIndexOfMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.indexOf(lookupData[i] + size));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void agronaIntArrayListIndexOfMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(agronaIntArrayList.indexOf(lookupData[i] + size));
        }
    }

    @Benchmark
    public void javaArrayListSetMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.set(size / 2, -1);
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListSetMiddle(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.setInt(size / 2, -1);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtIndex0(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.addFirst(-1);
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListInsertAtIndex0(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.addInt(0, -1);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtSizeHalf(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.add(size / 2, -1);
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListInsertAtSizeHalf(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.addInt(size / 2, -1);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemove(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.subList(0, size).clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListRemove(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.subList(0, size).clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtIndex0(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.removeFirst();
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListRemoveAtIndex0(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.removeAt(0);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtSizeHalf(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.remove(size / 2);
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListRemoveAtSizeHalf(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.removeAt(size / 2);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListClear(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void agronaIntArrayListClear(Blackhole blackhole) {
        IntArrayList list = agronaIntArrayListWork;
        list.clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListIterate(Blackhole blackhole) {
        javaArrayList.forEach(blackhole::consume);
    }

    @Benchmark
    public void agronaIntArrayListIterate(Blackhole blackhole) {
        agronaIntArrayList.forEachInt(blackhole::consume);
    }
}
