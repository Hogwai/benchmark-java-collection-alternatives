package com.hogwai.hppc;

import com.carrotsearch.hppc.IntArrayList;
import com.carrotsearch.hppc.cursors.IntCursor;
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
public class IntArrayListVsArrayList {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private static final int SEARCH_COUNT = 1024;

    private ArrayList<Integer> javaArrayList;
    private IntArrayList hppcIntArrayList;
    private int[] data;
    private int[] shuffledData;
    private int[] lookupData;
    private Random random;
    private ArrayList<Integer> javaArrayListRemoveWork;
    private IntArrayList hppcIntArrayListRemoveWork;
    private ArrayList<Integer> javaArrayListSetMiddleWork;
    private IntArrayList hppcIntArrayListSetMiddleWork;
    private ArrayList<Integer> javaArrayListInsertAtZeroWork;
    private IntArrayList hppcIntArrayListInsertAtZeroWork;
    private ArrayList<Integer> javaArrayListInsertAtMiddleWork;
    private IntArrayList hppcIntArrayListInsertAtMiddleWork;
    private ArrayList<Integer> javaArrayListRemoveAtZeroWork;
    private IntArrayList hppcIntArrayListRemoveAtZeroWork;
    private ArrayList<Integer> javaArrayListRemoveAtMiddleWork;
    private IntArrayList hppcIntArrayListRemoveAtMiddleWork;
    private ArrayList<Integer> javaArrayListSortWork;
    private IntArrayList hppcIntArrayListSortWork;
    private ArrayList<Integer> javaArrayListClearWork;
    private IntArrayList hppcIntArrayListClearWork;

    @Setup(Level.Trial)
    public void setup() {
        javaArrayList = new ArrayList<>(size);
        hppcIntArrayList = new IntArrayList(size);
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaArrayList.add(i);
            hppcIntArrayList.add(i);
        }
        // Deterministic lookup window used by contains/indexOf hit and miss benchmarks.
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
        javaArrayListRemoveWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListRemoveWork = copyHppcList();
        javaArrayListSetMiddleWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListSetMiddleWork = copyHppcList();
        javaArrayListInsertAtZeroWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListInsertAtZeroWork = copyHppcList();
        javaArrayListInsertAtMiddleWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListInsertAtMiddleWork = copyHppcList();
        javaArrayListRemoveAtZeroWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListRemoveAtZeroWork = copyHppcList();
        javaArrayListRemoveAtMiddleWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListRemoveAtMiddleWork = copyHppcList();
        javaArrayListSortWork = new ArrayList<>(size);
        hppcIntArrayListSortWork = new IntArrayList(size);
        for (int i = 0; i < size; i++) {
            javaArrayListSortWork.add(shuffledData[i]);
            hppcIntArrayListSortWork.add(shuffledData[i]);
        }
        javaArrayListClearWork = new ArrayList<>(javaArrayList);
        hppcIntArrayListClearWork = copyHppcList();
    }

    private IntArrayList copyHppcList() {
        IntArrayList list = new IntArrayList(size);
        for (int i = 0; i < size; i++) {
            list.add(hppcIntArrayList.get(i));
        }
        return list;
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
    public void hppcIntArrayListAdd(Blackhole blackhole) {
        IntArrayList list = new IntArrayList(size);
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
    public void hppcIntArrayListGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntArrayList.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaArrayListRemove(Blackhole blackhole) {
        javaArrayListRemoveWork.subList(0, size).clear();
        blackhole.consume(javaArrayListRemoveWork);
    }

    @Benchmark
    public void hppcIntArrayListRemove(Blackhole blackhole) {
        for (int i = size - 1; i >= 0; i--) {
            hppcIntArrayListRemoveWork.removeAt(i);
        }
        blackhole.consume(hppcIntArrayListRemoveWork);
    }

    @Benchmark
    public void javaArrayListIterate(Blackhole blackhole) {
        javaArrayList.forEach(blackhole::consume);
    }

    @Benchmark
    public void hppcIntArrayListIterate(Blackhole blackhole) {
        for (IntCursor intCursor : hppcIntArrayList) {
            blackhole.consume(intCursor.value);
        }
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
    public void hppcIntArrayListContainsHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(hppcIntArrayList.contains(lookupData[i]));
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
    public void hppcIntArrayListContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(hppcIntArrayList.contains(lookupData[i] + size));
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
    public void hppcIntArrayListIndexOfHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(hppcIntArrayList.indexOf(lookupData[i]));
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
    public void hppcIntArrayListIndexOfMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(hppcIntArrayList.indexOf(lookupData[i] + size));
        }
    }

    @Benchmark
    public void javaArrayListSetMiddle(Blackhole blackhole) {
        javaArrayListSetMiddleWork.set(size / 2, data[0]);
        blackhole.consume(javaArrayListSetMiddleWork);
    }

    @Benchmark
    public void hppcIntArrayListSetMiddle(Blackhole blackhole) {
        hppcIntArrayListSetMiddleWork.set(size / 2, data[0]);
        blackhole.consume(hppcIntArrayListSetMiddleWork);
    }

    @Benchmark
    public void javaArrayListInsertAtZero(Blackhole blackhole) {
        javaArrayListInsertAtZeroWork.addFirst(data[0]);
        blackhole.consume(javaArrayListInsertAtZeroWork);
    }

    @Benchmark
    public void hppcIntArrayListInsertAtZero(Blackhole blackhole) {
        hppcIntArrayListInsertAtZeroWork.insert(0, data[0]);
        blackhole.consume(hppcIntArrayListInsertAtZeroWork);
    }

    @Benchmark
    public void javaArrayListInsertAtMiddle(Blackhole blackhole) {
        javaArrayListInsertAtMiddleWork.add(size / 2, data[0]);
        blackhole.consume(javaArrayListInsertAtMiddleWork);
    }

    @Benchmark
    public void hppcIntArrayListInsertAtMiddle(Blackhole blackhole) {
        hppcIntArrayListInsertAtMiddleWork.insert(size / 2, data[0]);
        blackhole.consume(hppcIntArrayListInsertAtMiddleWork);
    }

    @Benchmark
    public void javaArrayListRemoveAtZero(Blackhole blackhole) {
        javaArrayListRemoveAtZeroWork.removeFirst();
        blackhole.consume(javaArrayListRemoveAtZeroWork);
    }

    @Benchmark
    public void hppcIntArrayListRemoveAtZero(Blackhole blackhole) {
        hppcIntArrayListRemoveAtZeroWork.removeAt(0);
        blackhole.consume(hppcIntArrayListRemoveAtZeroWork);
    }

    @Benchmark
    public void javaArrayListRemoveAtMiddle(Blackhole blackhole) {
        javaArrayListRemoveAtMiddleWork.remove(size / 2);
        blackhole.consume(javaArrayListRemoveAtMiddleWork);
    }

    @Benchmark
    public void hppcIntArrayListRemoveAtMiddle(Blackhole blackhole) {
        hppcIntArrayListRemoveAtMiddleWork.removeAt(size / 2);
        blackhole.consume(hppcIntArrayListRemoveAtMiddleWork);
    }

    @Benchmark
    public void javaArrayListSort(Blackhole blackhole) {
        Collections.sort(javaArrayListSortWork);
        blackhole.consume(javaArrayListSortWork);
    }

    @Benchmark
    public void hppcIntArrayListSort(Blackhole blackhole) {
        hppcIntArrayListSortWork.sort();
        blackhole.consume(hppcIntArrayListSortWork);
    }

    @Benchmark
    public void javaArrayListClear(Blackhole blackhole) {
        javaArrayListClearWork.clear();
        blackhole.consume(javaArrayListClearWork);
    }

    @Benchmark
    public void hppcIntArrayListClear(Blackhole blackhole) {
        hppcIntArrayListClearWork.clear();
        blackhole.consume(hppcIntArrayListClearWork);
    }
}
