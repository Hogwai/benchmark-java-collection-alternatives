package com.hogwai.hppc;

import com.carrotsearch.hppc.IntArrayList;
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

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private ArrayList<Integer> javaArrayList;
    private IntArrayList hppcIntArrayList;
    private int[] data;
    private Random random;

    @Setup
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
        ArrayList<Integer> list = new ArrayList<>(javaArrayList);
        for (int i = size - 1; i >= 0; i--) {
            list.remove(i);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void hppcIntArrayListRemove(Blackhole blackhole) {
        IntArrayList list = new IntArrayList(size);
        for (int i = 0; i < size; i++) {
            list.add(hppcIntArrayList.get(i));
        }
        for (int i = size - 1; i >= 0; i--) {
            list.removeAt(i);
        }
        blackhole.consume(list);
    }

    @Benchmark
    public void javaArrayListIterate(Blackhole blackhole) {
        javaArrayList.forEach(blackhole::consume);
    }

    @Benchmark
    public void hppcIntArrayListIterate(Blackhole blackhole) {
        for (var c = hppcIntArrayList.iterator(); c.hasNext(); ) {
            blackhole.consume(c.next().value);
        }
    }
}
