package com.hogwai.eclipsecollections;

import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.impl.factory.primitive.IntLists;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class MutableIntListVsArrayList {

    private static final int SEARCH_COUNT = 1024;

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private ArrayList<Integer> javaArrayList;
    private MutableIntList eclipseIntArrayList;
    private int[] data;
    private int[] shuffledData;
    private int[] lookupData;
    private Random random;

    private ArrayList<Integer> javaRemoveWork;
    private MutableIntList eclipseRemoveWork;
    private ArrayList<Integer> javaSetWork;
    private MutableIntList eclipseSetWork;
    private ArrayList<Integer> javaInsertAtZeroWork;
    private MutableIntList eclipseInsertAtZeroWork;
    private ArrayList<Integer> javaInsertAtMiddleWork;
    private MutableIntList eclipseInsertAtMiddleWork;
    private ArrayList<Integer> javaRemoveAtZeroWork;
    private MutableIntList eclipseRemoveAtZeroWork;
    private ArrayList<Integer> javaRemoveAtMiddleWork;
    private MutableIntList eclipseRemoveAtMiddleWork;
    private ArrayList<Integer> javaSortWork;
    private MutableIntList eclipseSortWork;
    private ArrayList<Integer> javaClearWork;
    private MutableIntList eclipseClearWork;

    @Setup(Level.Trial)
    public void setup() {
        javaArrayList = new ArrayList<>(size);
        eclipseIntArrayList = IntLists.mutable.withInitialCapacity(size);
        data = new int[size];
        lookupData = new int[SEARCH_COUNT];
        for (int i = 0; i < SEARCH_COUNT; i++) {
            lookupData[i] = (int) ((long) i * size / SEARCH_COUNT);
        }
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaArrayList.add(i);
            eclipseIntArrayList.add(i);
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
    public void invocationSetup() {
        javaRemoveWork = new ArrayList<>(javaArrayList);
        eclipseRemoveWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaSetWork = new ArrayList<>(javaArrayList);
        eclipseSetWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaInsertAtZeroWork = new ArrayList<>(javaArrayList);
        eclipseInsertAtZeroWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaInsertAtMiddleWork = new ArrayList<>(javaArrayList);
        eclipseInsertAtMiddleWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaRemoveAtZeroWork = new ArrayList<>(javaArrayList);
        eclipseRemoveAtZeroWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaRemoveAtMiddleWork = new ArrayList<>(javaArrayList);
        eclipseRemoveAtMiddleWork = IntLists.mutable.withAll(eclipseIntArrayList);
        javaSortWork = new ArrayList<>(size);
        eclipseSortWork = IntLists.mutable.withInitialCapacity(size);
        for (int i = 0; i < size; i++) {
            javaSortWork.add(shuffledData[i]);
            eclipseSortWork.add(shuffledData[i]);
        }
        javaClearWork = new ArrayList<>(javaArrayList);
        eclipseClearWork = IntLists.mutable.withAll(eclipseIntArrayList);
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
    public void eclipseIntArrayListAdd(Blackhole blackhole) {
        MutableIntList list = IntLists.mutable.withInitialCapacity(size);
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
    public void eclipseIntArrayListGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntArrayList.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaArrayListRemove(Blackhole blackhole) {
        ArrayList<Integer> list = javaRemoveWork;
        list.subList(0, size).clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListRemove(Blackhole blackhole) {
        MutableIntList list = eclipseRemoveWork;
        for (int i = size - 1; i >= 0; i--) {
            list.removeAtIndex(i);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListIterate(Blackhole blackhole) {
        javaArrayList.forEach(blackhole::consume);
    }

    @Benchmark
    public void eclipseIntArrayListIterate(Blackhole blackhole) {
        eclipseIntArrayList.forEach(blackhole::consume);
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
    public void eclipseIntArrayListContainsHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(eclipseIntArrayList.contains(lookupData[i]));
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
    public void eclipseIntArrayListContainsMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(eclipseIntArrayList.contains(lookupData[i] + size));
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
    public void eclipseIntArrayListIndexOfHit(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(eclipseIntArrayList.indexOf(lookupData[i]));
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
    public void eclipseIntArrayListIndexOfMiss(Blackhole blackhole) {
        for (int i = 0; i < SEARCH_COUNT; i++) {
            blackhole.consume(eclipseIntArrayList.indexOf(lookupData[i] + size));
        }
    }

    @Benchmark
    public void javaArrayListSetMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaSetWork;
        blackhole.consume(list.set(size / 2, 42));
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListSetMiddle(Blackhole blackhole) {
        MutableIntList list = eclipseSetWork;
        blackhole.consume(list.set(size / 2, 42));
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtZero(Blackhole blackhole) {
        ArrayList<Integer> list = javaInsertAtZeroWork;
        list.addFirst(data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListInsertAtZero(Blackhole blackhole) {
        MutableIntList list = eclipseInsertAtZeroWork;
        list.addAtIndex(0, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListInsertAtMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaInsertAtMiddleWork;
        list.add(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListInsertAtMiddle(Blackhole blackhole) {
        MutableIntList list = eclipseInsertAtMiddleWork;
        list.addAtIndex(size / 2, data[0]);
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtZero(Blackhole blackhole) {
        ArrayList<Integer> list = javaRemoveAtZeroWork;
        blackhole.consume(list.removeFirst());
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListRemoveAtZero(Blackhole blackhole) {
        MutableIntList list = eclipseRemoveAtZeroWork;
        blackhole.consume(list.removeAtIndex(0));
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListRemoveAtMiddle(Blackhole blackhole) {
        ArrayList<Integer> list = javaRemoveAtMiddleWork;
        blackhole.consume(list.remove(size / 2));
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListRemoveAtMiddle(Blackhole blackhole) {
        MutableIntList list = eclipseRemoveAtMiddleWork;
        blackhole.consume(list.removeAtIndex(size / 2));
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListSort(Blackhole blackhole) {
        ArrayList<Integer> list = javaSortWork;
        list.sort(Comparator.naturalOrder());
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListSort(Blackhole blackhole) {
        MutableIntList list = eclipseSortWork;
        list.sortThis();
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListClear(Blackhole blackhole) {
        ArrayList<Integer> list = javaClearWork;
        list.clear();
        blackhole.consume(list);
    }

    @Benchmark
    public void eclipseIntArrayListClear(Blackhole blackhole) {
        MutableIntList list = eclipseClearWork;
        list.clear();
        blackhole.consume(list);
    }
}
