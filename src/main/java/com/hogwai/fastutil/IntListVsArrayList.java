package com.hogwai.fastutil;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntComparators;
import it.unimi.dsi.fastutil.ints.IntList;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class IntListVsArrayList {

    /** Number of lookups executed by each contains/indexOf benchmark invocation. */
    private static final int SEARCH_COUNT = 1024;

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private ArrayList<Integer> javaArrayList;
    private IntList fastUtilList;
    private int[] data;
    private int[] shuffledData;
    private int[] lookupData;
    private Random random;
    private ArrayList<Integer> javaArrayListWork;
    private IntList fastUtilListWork;
    private ArrayList<Integer> javaArrayListSortWork;
    private IntList fastUtilListSortWork;

    @Setup
    public void setup() {
        javaArrayList = new ArrayList<>(size);
        fastUtilList = new IntArrayList(size);
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaArrayList.add(i);
            fastUtilList.add(i);
        }
        // Deterministic, evenly spread query keys shared by both contains/indexOf benchmarks.
        lookupData = new int[SEARCH_COUNT];
        for (int i = 0; i < SEARCH_COUNT; i++) {
            lookupData[i] = (int) ((long) i * size / SEARCH_COUNT);
        }
        // Deterministic, unsorted permutation, identical for both sort benchmarks.
        shuffledData = data.clone();
        Random shuffle = new Random(42);
        for (int i = shuffledData.length - 1; i > 0; i--) {
            int j = shuffle.nextInt(i + 1);
            int tmp = shuffledData[i];
            shuffledData[i] = shuffledData[j];
            shuffledData[j] = tmp;
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaArrayListWork = new ArrayList<>(javaArrayList);
        fastUtilListWork = new IntArrayList(fastUtilList);

        javaArrayListSortWork = new ArrayList<>(size);
        fastUtilListSortWork = new IntArrayList(size);
        for (int i = 0; i < size; i++) {
            javaArrayListSortWork.add(shuffledData[i]);
            fastUtilListSortWork.add(shuffledData[i]);
        }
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
    public void fastUtilListAdd(Blackhole blackhole) {
        IntList list = new IntArrayList(size);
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
    public void fastUtilListGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilList.getInt(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaArrayListRemove(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.subList(0, size).clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListRemove(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        for (int i = size - 1; i >= 0; i--) {
            list.removeInt(i);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListIterate(Blackhole blackhole) {
        javaArrayList.forEach(blackhole::consume);
    }

    @Benchmark
    public void fastUtilListIterate(Blackhole blackhole) {
        fastUtilList.forEach(blackhole::consume);
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListContainsHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.contains(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void fastUtilListContainsHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(fastUtilList.contains(lookupData[i]));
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
    public void fastUtilListContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(fastUtilList.contains(lookupData[i] + size));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void javaArrayListIndexOfHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(javaArrayList.indexOf(lookupData[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(SEARCH_COUNT)
    public void fastUtilListIndexOfHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(fastUtilList.indexOf(lookupData[i]));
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
    public void fastUtilListIndexOfMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(fastUtilList.indexOf(lookupData[i] + size));
        }
    }

    @Benchmark
    public void javaArrayListSetMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.set(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListSetMiddle(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.set(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtZero(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.addFirst(data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListInsertAtZero(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.add(0, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.add(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListInsertAtMiddle(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.add(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtZero(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.removeFirst();
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListRemoveAtZero(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.removeInt(0);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.remove(size / 2);
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListRemoveAtMiddle(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.removeInt(size / 2);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListSort(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListSortWork;
        Collections.sort(list);
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListSort(Blackhole blackhole) {
        IntList list = fastUtilListSortWork;
        list.sort(IntComparators.NATURAL_COMPARATOR);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListClear(Blackhole blackhole) {
        ArrayList<Integer> list = javaArrayListWork;
        list.clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void fastUtilListClear(Blackhole blackhole) {
        IntList list = fastUtilListWork;
        list.clear();
        blackhole.consume(list);
    }
}
