package com.hogwai.fastutil;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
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
public class Int2IntOpenHashMapVsHashMap {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashMap<Integer, Integer> javaHashMap;
    private Int2IntOpenHashMap fastUtilMap;
    private int[] keys;
    private Random random;
    private HashMap<Integer, Integer> javaHashMapPutExistingWork;
    private Int2IntOpenHashMap fastUtilMapPutExistingWork;
    private HashMap<Integer, Integer> javaHashMapClearWork;
    private Int2IntOpenHashMap fastUtilMapClearWork;
    private HashMap<Integer, Integer> javaHashMapRemoveWork;
    private Int2IntOpenHashMap fastUtilMapRemoveWork;

    @Setup
    public void setup() {
        javaHashMap = HashMap.newHashMap(size);
        fastUtilMap = new Int2IntOpenHashMap(size);
        keys = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            keys[i] = i;
            javaHashMap.put(i, i);
            fastUtilMap.put(i, i);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashMapPutExistingWork = new HashMap<>(javaHashMap);
        fastUtilMapPutExistingWork = new Int2IntOpenHashMap(fastUtilMap);
        javaHashMapClearWork = new HashMap<>(javaHashMap);
        fastUtilMapClearWork = new Int2IntOpenHashMap(fastUtilMap);
        javaHashMapRemoveWork = new HashMap<>(javaHashMap);
        fastUtilMapRemoveWork = new Int2IntOpenHashMap(fastUtilMap);
    }

    @Benchmark
    public void javaHashMapPut(Blackhole blackhole) {
        HashMap<Integer, Integer> map = HashMap.newHashMap(size);
        for (int i = 0; i < size; i++) {
            map.put(keys[i], keys[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void fastUtilMapPut(Blackhole blackhole) {
        Int2IntOpenHashMap map = new Int2IntOpenHashMap(size);
        for (int i = 0; i < size; i++) {
            map.put(keys[i], keys[i]);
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
    public void fastUtilMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaHashMapRemove(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapRemoveWork;
        for (int i = 0; i < size; i++) {
            map.remove(keys[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void fastUtilMapRemove(Blackhole blackhole) {
        Int2IntOpenHashMap map = fastUtilMapRemoveWork;
        for (int i = 0; i < size; i++) {
            map.remove(keys[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((_, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void fastUtilMapIterate(Blackhole blackhole) {
        fastUtilMap.forEach((_, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void javaHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(keys[i] + size));
        }
    }

    @Benchmark
    public void fastUtilMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilMap.get(keys[i] + size));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(keys[i]));
        }
    }

    @Benchmark
    public void fastUtilMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilMap.containsKey(keys[i]));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(keys[i] + size));
        }
    }

    @Benchmark
    public void fastUtilMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(fastUtilMap.containsKey(keys[i] + size));
        }
    }

    @Benchmark
    public void javaHashMapPutExisting(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapPutExistingWork;
        for (int i = 0; i < size; i++) {
            map.put(keys[i], keys[i] + 1);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void fastUtilMapPutExisting(Blackhole blackhole) {
        Int2IntOpenHashMap map = fastUtilMapPutExistingWork;
        for (int i = 0; i < size; i++) {
            map.put(keys[i], keys[i] + 1);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapPutAll(Blackhole blackhole) {
        HashMap<Integer, Integer> map = HashMap.newHashMap(size);
        map.putAll(javaHashMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void fastUtilMapPutAll(Blackhole blackhole) {
        Int2IntOpenHashMap map = new Int2IntOpenHashMap(size);
        map.putAll(fastUtilMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapKeySetIterate(Blackhole blackhole) {
        javaHashMap.keySet().forEach(blackhole::consume);
    }

    @Benchmark
    public void fastUtilMapKeySetIterate(Blackhole blackhole) {
        fastUtilMap.keySet().forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashMapValuesIterate(Blackhole blackhole) {
        javaHashMap.values().forEach(blackhole::consume);
    }

    @Benchmark
    public void fastUtilMapValuesIterate(Blackhole blackhole) {
        fastUtilMap.values().forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashMapEntrySetIterate(Blackhole blackhole) {
        javaHashMap.forEach((key, value) -> blackhole.consume(key ^ value));
    }

    @Benchmark
    public void fastUtilMapEntrySetIterate(Blackhole blackhole) {
        fastUtilMap.int2IntEntrySet().fastForEach(e -> blackhole.consume(e.getIntKey() ^ e.getIntValue()));
    }

    @Benchmark
    public void javaHashMapClear(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapClearWork;
        map.clear();
        blackhole.consume(map);
    }

    @Benchmark
    public void fastUtilMapClear(Blackhole blackhole) {
        Int2IntOpenHashMap map = fastUtilMapClearWork;
        map.clear();
        blackhole.consume(map);
    }
}
