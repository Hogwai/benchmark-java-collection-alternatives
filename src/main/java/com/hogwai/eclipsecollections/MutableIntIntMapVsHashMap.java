package com.hogwai.eclipsecollections;

import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.impl.factory.primitive.IntIntMaps;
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
public class MutableIntIntMapVsHashMap {

    @Param({"100", "1000", "10000", "100000"})
    public int size;

    private HashMap<Integer, Integer> javaHashMap;
    private MutableIntIntMap eclipseIntIntHashMap;
    private int[] data;
    private Random random;

    private HashMap<Integer, Integer> javaRemoveWork;
    private MutableIntIntMap eclipseRemoveWork;
    private HashMap<Integer, Integer> javaPutExistingWork;
    private MutableIntIntMap eclipsePutExistingWork;
    private HashMap<Integer, Integer> javaClearWork;
    private MutableIntIntMap eclipseClearWork;

    @Setup
    public void setup() {
        javaHashMap = HashMap.newHashMap(size);
        eclipseIntIntHashMap = IntIntMaps.mutable.withInitialCapacity(size);
        data = new int[size];
        random = new Random(42);
        for (int i = 0; i < size; i++) {
            data[i] = i;
            javaHashMap.put(i, i);
            eclipseIntIntHashMap.put(i, i);
        }
    }

    @Setup(Level.Invocation)
    public void invocationSetup() {
        javaRemoveWork = new HashMap<>(javaHashMap);
        eclipseRemoveWork = IntIntMaps.mutable.withAll(eclipseIntIntHashMap);
        javaPutExistingWork = new HashMap<>(javaHashMap);
        eclipsePutExistingWork = IntIntMaps.mutable.withAll(eclipseIntIntHashMap);
        javaClearWork = new HashMap<>(javaHashMap);
        eclipseClearWork = IntIntMaps.mutable.withAll(eclipseIntIntHashMap);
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
    public void eclipseIntIntHashMapPut(Blackhole blackhole) {
        MutableIntIntMap map = IntIntMaps.mutable.withInitialCapacity(size);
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
    public void eclipseIntIntHashMapGet(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntIntHashMap.get(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaHashMapRemove(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaRemoveWork;
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void eclipseIntIntHashMapRemove(Blackhole blackhole) {
        MutableIntIntMap map = eclipseRemoveWork;
        for (int i = 0; i < size; i++) {
            map.remove(data[i]);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapIterate(Blackhole blackhole) {
        javaHashMap.forEach((_, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void eclipseIntIntHashMapIterate(Blackhole blackhole) {
        eclipseIntIntHashMap.forEachKeyValue((_, v) -> blackhole.consume(v));
    }

    @Benchmark
    public void javaHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.get(size + i));
        }
    }

    @Benchmark
    public void eclipseIntIntHashMapGetMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntIntHashMap.get(size + i));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(random.nextInt(size)));
        }
    }

    @Benchmark
    public void eclipseIntIntHashMapContainsKeyHit(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntIntHashMap.containsKey(random.nextInt(size)));
        }
    }

    @Benchmark
    public void javaHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(javaHashMap.containsKey(size + i));
        }
    }

    @Benchmark
    public void eclipseIntIntHashMapContainsKeyMiss(Blackhole blackhole) {
        for (int i = 0; i < size; i++) {
            blackhole.consume(eclipseIntIntHashMap.containsKey(size + i));
        }
    }

    @Benchmark
    public void javaHashMapPutExisting(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaPutExistingWork;
        for (int i = 0; i < size; i++) {
            map.put(data[i], data[i] + 1);
        }
        blackhole.consume(map);
    }

    @Benchmark
    public void eclipseIntIntHashMapPutExisting(Blackhole blackhole) {
        MutableIntIntMap map = eclipsePutExistingWork;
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
    public void eclipseIntIntHashMapPutAll(Blackhole blackhole) {
        MutableIntIntMap map = IntIntMaps.mutable.withInitialCapacity(size);
        map.putAll(eclipseIntIntHashMap);
        blackhole.consume(map);
    }

    @Benchmark
    public void javaHashMapKeyIterate(Blackhole blackhole) {
        javaHashMap.keySet().forEach(blackhole::consume);
    }

    @Benchmark
    public void eclipseIntIntHashMapKeyIterate(Blackhole blackhole) {
        eclipseIntIntHashMap.keySet().forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashMapValueIterate(Blackhole blackhole) {
        javaHashMap.values().forEach(blackhole::consume);
    }

    @Benchmark
    public void eclipseIntIntHashMapValueIterate(Blackhole blackhole) {
        eclipseIntIntHashMap.values().forEach(blackhole::consume);
    }

    @Benchmark
    public void javaHashMapEntrySetIterate(Blackhole blackhole) {
        javaHashMap.forEach((key, value) -> blackhole.consume(key ^ value));
    }

    @Benchmark
    public void eclipseIntIntHashMapEntrySetIterate(Blackhole blackhole) {
        eclipseIntIntHashMap.forEachKeyValue((k, v) -> blackhole.consume(k ^ v));
    }

    @Benchmark
    public void javaHashMapClear(Blackhole blackhole) {
        HashMap<Integer, Integer> map = javaClearWork;
        map.clear();
        blackhole.consume(map);
    }

    @Benchmark
    public void eclipseIntIntHashMapClear(Blackhole blackhole) {
        MutableIntIntMap map = eclipseClearWork;
        map.clear();
        blackhole.consume(map);
    }
}
