package com.college.courseregistration.dsa;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Custom HashMap implementation using separate chaining for collision resolution.
 * Demonstrates O(1) average time complexity for course lookup and indexing.
 *
 * @param <K> Key type (e.g. courseCode or ID)
 * @param <V> Value type (e.g. Course or CourseDTO)
 */
public class CustomHashMap<K, V> {

    static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        public Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }
    }

    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    @SuppressWarnings("unchecked")
    private Entry<K, V>[] buckets;
    private int capacity;
    private final float loadFactor;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity, float loadFactor) {
        this.capacity = initialCapacity > 0 ? initialCapacity : DEFAULT_INITIAL_CAPACITY;
        this.loadFactor = loadFactor > 0 ? loadFactor : DEFAULT_LOAD_FACTOR;
        this.buckets = new Entry[this.capacity];
        this.size = 0;
    }

    public CustomHashMap() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    private int hash(K key) {
        if (key == null) {
            return 0;
        }
        int h = key.hashCode();
        // Spread higher bits and ensure positive index
        h = (h ^ (h >>> 16)) & 0x7fffffff;
        return h % capacity;
    }

    /**
     * Put a key-value mapping into the hash map.
     * Time complexity: O(1) average, O(n) worst case.
     */
    public V put(K key, V value) {
        if (size >= capacity * loadFactor) {
            resize();
        }

        int index = hash(key);
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (Objects.equals(current.key, key)) {
                V oldValue = current.value;
                current.value = value;
                return oldValue;
            }
            current = current.next;
        }

        // Insert at the head of the bucket linked list
        buckets[index] = new Entry<>(key, value, buckets[index]);
        size++;
        return null;
    }

    /**
     * Retrieve the value associated with the specified key.
     * Time complexity: O(1) average.
     */
    public V get(K key) {
        int index = hash(key);
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Check if the map contains a mapping for the specified key.
     */
    public boolean containsKey(K key) {
        int index = hash(key);
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (Objects.equals(current.key, key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Remove the mapping for a key from this map if it is present.
     */
    public V remove(K key) {
        int index = hash(key);
        Entry<K, V> current = buckets[index];
        Entry<K, V> prev = null;

        while (current != null) {
            if (Objects.equals(current.key, key)) {
                if (prev == null) {
                    buckets[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return current.value;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    /**
     * Returns all values in this map.
     */
    public List<V> values() {
        List<V> result = new ArrayList<>(size);
        for (Entry<K, V> head : buckets) {
            Entry<K, V> current = head;
            while (current != null) {
                result.add(current.value);
                current = current.next;
            }
        }
        return result;
    }

    /**
     * Returns all keys in this map.
     */
    public Set<K> keySet() {
        Set<K> keys = new HashSet<>(size);
        for (Entry<K, V> head : buckets) {
            Entry<K, V> current = head;
            while (current != null) {
                keys.add(current.key);
                current = current.next;
            }
        }
        return keys;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        this.buckets = new Entry[this.capacity];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int newCapacity = capacity * 2;
        Entry<K, V>[] newBuckets = new Entry[newCapacity];
        int oldCapacity = capacity;
        this.capacity = newCapacity;

        for (int i = 0; i < oldCapacity; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                Entry<K, V> next = current.next;
                int newIndex = hash(current.key);
                current.next = newBuckets[newIndex];
                newBuckets[newIndex] = current;
                current = next;
            }
        }
        this.buckets = newBuckets;
    }
}
