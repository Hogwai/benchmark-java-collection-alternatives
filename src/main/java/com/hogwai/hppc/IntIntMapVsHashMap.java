package com.hogwai.hppc;

import com.carrotsearch.hppc.IntIntHashMap;
import com.carrotsearch.hppc.IntIntMap;
import com.carrotsearch.hppc.cursors.IntCursor;
import com.carrotsearch.hppc.cursors.IntIntCursor;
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
    private HashMap<Integer, Integer> javaHashMapRemoveWork;
    private IntIntMap hppcIntIntMapRemoveWork;
    private HashMap<Integer, Integer> javaHashMapPutExistingWork;
    private IntIntMap hppcIntIntMapPutExistingWork;
    private HashMap<Integer, Integer> javaHashMapClearWork;
    private IntIntMap hppcIntIntMapClearWork;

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

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashMapRemoveWork = new HashMap<>(javaHashMap);
        hppcIntIntMapRemoveWork = new IntIntHashMap(size);
        hppcIntIntMapRemoveWork.putAll(hppcIntIntMap);

        javaHashMapPutExistingWork = new HashMap<>(javaHashMap);
        hppcIntIntMapPutExistingWork = new IntIntHashMap(size);
        hppcIntIntMapPutExistingWork.putAll(hppcIntIntMap);

        javaHashMapClearWork = new HashMap<>(javaHashMap);
        hppcIntIntMapClearWork = new IntIntHashMap(size);
        hppcIntIntMapClearWork.putAll(hppcIntIntMap);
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
        for (int i = 0; i < size; i++) {
            javaHashMapRemoveWork.remove(data[i]);
        }
        blackhole.consume(javaHashMapRemoveWork);
    }

    @Benchmark
    public void hppcIntIntMapRemove(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            hppcIntIntMapRemoveWork.remove(data[i]);
        }
        blackhole.consume(hppcIntIntMapRemoveWork);
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((k, v) -> blackhole.consume(k ^ v));
    }

    @Benchmark
    public void hppcIntIntMapIterate(Blackhole blackhole) {
        for (IntIntCursor e : hppcIntIntMap) {
            blackhole.consume(e.key ^ e.value);
        }
    }

    @Benchmark
    public void javaHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(random.nextInt(size) + size));
        }
    }

    @Benchmark
    public void hppcIntIntMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntIntMap.get(random.nextInt(size) + size));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(data[i]));
        }
    }

    @Benchmark
    public void hppcIntIntMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntIntMap.containsKey(data[i]));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(data[i] + size));
        }
    }

    @Benchmark
    public void hppcIntIntMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(hppcIntIntMap.containsKey(data[i] + size));
        }
    }

    @Benchmark
    public void javaHashMapPutExisting(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            javaHashMapPutExistingWork.put(data[i], data[i] ^ 1);
        }
        blackhole.consume(javaHashMapPutExistingWork);
    }

    @Benchmark
    public void hppcIntIntMapPutExisting(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            hppcIntIntMapPutExistingWork.put(data[i], data[i] ^ 1);
        }
        blackhole.consume(hppcIntIntMapPutExistingWork);
    }

    @Benchmark
    public void javaHashMapPutAll(Blackhole blackhole) {
        HashMap<Integer, Integer> map = HashMap.newHashMap(size);
        map.putAll(javaHashMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void hppcIntIntMapPutAll(Blackhole blackhole) {
        IntIntMap map = new IntIntHashMap(size);
        map.putAll(hppcIntIntMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapIterateKeys(Blackhole blackhole) {
        javaHashMap.keySet().forEach(blackhole::consume);
    }

    @Benchmark
    public void hppcIntIntMapIterateKeys(Blackhole blackhole) {
        for (IntCursor intCursor : hppcIntIntMap.keys()) {
            blackhole.consume(intCursor.value);
        }
    }

    @Benchmark
    public void javaHashMapIterateValues(Blackhole blackhole) {
        javaHashMap.values().forEach(blackhole::consume);
    }

    @Benchmark
    public void hppcIntIntMapIterateValues(Blackhole blackhole) {
        for (IntCursor intCursor : hppcIntIntMap.values()) {
            blackhole.consume(intCursor.value);
        }
    }

    @Benchmark
    public void javaHashMapIterateEntries(Blackhole blackhole) {
        javaHashMap.forEach((key, value) -> blackhole.consume(key ^ value));
    }

    @Benchmark
    public void hppcIntIntMapIterateEntries(Blackhole blackhole) {
        for (IntIntCursor e : hppcIntIntMap) {
            blackhole.consume(e.key ^ e.value);
        }
    }

    @Benchmark
    public void javaHashMapClear(Blackhole blackhole) {
        javaHashMapClearWork.clear();
        blackhole.consume(javaHashMapClearWork);
    }

    @Benchmark
    public void hppcIntIntMapClear(Blackhole blackhole) {
        hppcIntIntMapClearWork.clear();
        blackhole.consume(hppcIntIntMapClearWork);
    }
}
