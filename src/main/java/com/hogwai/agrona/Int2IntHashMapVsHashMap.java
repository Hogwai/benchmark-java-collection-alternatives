package com.hogwai.agrona;

import org.agrona.collections.Int2IntHashMap;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class Int2IntHashMapVsHashMap {

    private static final float LOAD_FACTOR = 0.65f;
    private static final int MISSING_VALUE = Integer.MIN_VALUE;

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashMap<Integer, Integer> javaHashMap;
    private Int2IntHashMap agronaInt2IntHashMap;
    private HashMap<Integer, Integer> javaHashMapWork;
    private Int2IntHashMap agronaInt2IntHashMapWork;
    private int[] data;
    private Random random;

    private static int capacityFor(int size) {
        return (int) Math.ceil(size / LOAD_FACTOR);
    }

    @Setup
    public void setup() {
        javaHashMap = HashMap.newHashMap(size);
        agronaInt2IntHashMap = new Int2IntHashMap(capacityFor(size), LOAD_FACTOR, MISSING_VALUE);
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashMap.put(i, i);
            agronaInt2IntHashMap.put(i, i);
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        javaHashMapWork = new HashMap<>(javaHashMap);
        agronaInt2IntHashMapWork = new Int2IntHashMap(capacityFor(size), LOAD_FACTOR, MISSING_VALUE);
        agronaInt2IntHashMap.forEachInt(agronaInt2IntHashMapWork::put);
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
    public void agronaInt2IntHashMapPut(Blackhole blackhole) {
        Int2IntHashMap map = new Int2IntHashMap(capacityFor(size), LOAD_FACTOR, MISSING_VALUE);
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapPutExisting(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapWork;
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i] + 1);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void agronaInt2IntHashMapPutExisting(Blackhole blackhole) {
        Int2IntHashMap map = agronaInt2IntHashMapWork;
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i] + 1);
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
    public void agronaInt2IntHashMapPutAll(Blackhole blackhole) {
        Int2IntHashMap map = new Int2IntHashMap(capacityFor(size), LOAD_FACTOR, MISSING_VALUE);
        map.putAll(agronaInt2IntHashMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaInt2IntHashMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(size + i));
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaInt2IntHashMap.get(size + i));
        }
    }

    @Benchmark
    public void javaHashMapContainsKey(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(data[i]));
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapContainsKey(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaInt2IntHashMap.containsKey(data[i]));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(size + i));
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(agronaInt2IntHashMap.containsKey(size + i));
        }
    }

    @Benchmark
    public void javaHashMapRemove(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapWork;
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void agronaInt2IntHashMapRemove(Blackhole blackhole) {
        Int2IntHashMap map = agronaInt2IntHashMapWork;
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapClear(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaHashMapWork;
        map.clear();
        blackhole.consume(map);
    }

    @Benchmark
    public void agronaInt2IntHashMapClear(Blackhole blackhole) {
        Int2IntHashMap map = agronaInt2IntHashMapWork;
        map.clear();
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapKeySetIterate(Blackhole blackhole) {
        for (Integer key : javaHashMap.keySet()) {
            blackhole.consume(key);
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapKeySetIterate(Blackhole blackhole) {
        for (Int2IntHashMap.KeyIterator it = agronaInt2IntHashMap.keySet().iterator(); it.hasNext(); ) {
            blackhole.consume(it.nextValue());
        }
    }

    @Benchmark
    public void javaHashMapValuesIterate(Blackhole blackhole) {
        for (Integer value : javaHashMap.values()) {
            blackhole.consume(value);
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapValuesIterate(Blackhole blackhole) {
        for (Int2IntHashMap.ValueIterator it = agronaInt2IntHashMap.values().iterator(); it.hasNext(); ) {
            blackhole.consume(it.nextValue());
        }
    }

    @Benchmark
    public void javaHashMapEntrySetIterate(Blackhole blackhole) {
        for (Map.Entry<Integer, Integer> entry : javaHashMap.entrySet()) {
            blackhole.consume(entry.getKey() ^ entry.getValue());
        }
    }

    @Benchmark
    public void agronaInt2IntHashMapEntrySetIterate(Blackhole blackhole) {
        for (Int2IntHashMap.EntryIterator it = agronaInt2IntHashMap.entrySet().iterator(); it.hasNext(); ) {
            it.next();
            blackhole.consume(it.getIntKey() ^ it.getIntValue());
        }
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((k, v) -> blackhole.consume(k ^ v));
    }

    @Benchmark
    public void agronaInt2IntHashMapIterate(Blackhole blackhole) {
        agronaInt2IntHashMap.forEachInt((k, v) -> blackhole.consume(k ^ v));
    }
}
