package com.hogwai.hppc;

import com.carrotsearch.hppc.IntIntHashMap;
import com.carrotsearch.hppc.IntIntMap;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class IntIntMapVsHashMap {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashMap<Integer, Integer> javaHashMap;
    private IntIntMap hppcIntIntMap;
    private int[] data;
    private Random random;

    @Setup
    public void setup() {
        javaHashMap = HashMap.newHashMap(size);
        hppcIntIntMap = new IntIntHashMap(size);
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashMap.put(i, i);
            hppcIntIntMap.put(i, i);
        }
    }

    @Benchmark
    public void javaHashMapPut(Blackhole blackhole) {
        HashMap<Integer, Integer> map = HashMap.newHashMap(size);
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void hppcIntIntMapPut(Blackhole blackhole) {
        IntIntMap map = new IntIntHashMap(size);
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void hppcIntIntMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntIntMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaHashMapRemove(Blackhole blackhole) {
        HashMap<Integer, Integer> map = new HashMap<>(javaHashMap);
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void hppcIntIntMapRemove(Blackhole blackhole) {
        IntIntMap map = new IntIntHashMap(size);
        for (var c = hppcIntIntMap.iterator(); c.hasNext(); ) {
            var e = c.next();
            map.put(e.key, e.value);
        }
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((k, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void hppcIntIntMapIterate(Blackhole blackhole) {
        for (var c = hppcIntIntMap.iterator(); c.hasNext(); ) {
            blackhole.consume(c.next().value);
        }
    }
}
