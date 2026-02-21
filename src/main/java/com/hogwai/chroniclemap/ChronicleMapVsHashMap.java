package com.hogwai.chroniclemap;

import net.openhft.chronicle.map.ChronicleMap;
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
public class ChronicleMapVsHashMap {

    @Param({"100000", "1000000", "10000000"})
    public int size;

    private HashMap<Integer, Integer> javaHashMap;
    private ChronicleMap<Integer, Integer> chronicleMap;
    private int[] data;
    private Random random;

    @Setup
    public void setup() {
        javaHashMap = HashMap.newHashMap(size);
        chronicleMap = ChronicleMap
                .of(Integer.class, Integer.class)
                .name("test-map")
                .entries(size)
                .create();
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashMap.put(i, i);
            chronicleMap.put(i, i);
        }
    }

    @TearDown
    public void tearDown() {
        chronicleMap.close();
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
    public void chronicleMapPut(Blackhole blackhole) {
        ChronicleMap<Integer, Integer> map = ChronicleMap
                .of(Integer.class, Integer.class)
                .name("test-put-map")
                .entries(size)
                .create();
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i]);
        }
        blackhole.consume(map);
        map.close();
    }

    @Benchmark
    public void javaHashMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void chronicleMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(chronicleMap.get(random.nextInt(size)));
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
    public void chronicleMapRemove(Blackhole blackhole) {
        ChronicleMap<Integer, Integer> map = ChronicleMap
                .of(Integer.class, Integer.class)
                .name("test-remove-map")
                .entries(size)
                .create();
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i]);
        }
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
        map.close();
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((k, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void chronicleMapIterate(Blackhole blackhole) {
        chronicleMap.forEach((k, v) -> blackhole.consume(v));
    }
}
