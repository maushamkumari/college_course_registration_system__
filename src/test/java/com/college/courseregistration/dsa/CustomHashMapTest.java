package com.college.courseregistration.dsa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomHashMapTest {

    private CustomHashMap<String, String> map;

    @BeforeEach
    public void setUp() {
        map = new CustomHashMap<>();
    }

    @Test
    public void testPutAndGet() {
        assertNull(map.put("CS101", "Intro to Programming"));
        assertEquals("Intro to Programming", map.get("CS101"));
        assertEquals(1, map.size());

        // Update value
        String old = map.put("CS101", "Intro to CS in Java");
        assertEquals("Intro to Programming", old);
        assertEquals("Intro to CS in Java", map.get("CS101"));
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsKeyAndRemove() {
        map.put("CS101", "Intro to Programming");
        map.put("MATH101", "Calculus I");

        assertTrue(map.containsKey("CS101"));
        assertTrue(map.containsKey("MATH101"));
        assertFalse(map.containsKey("PHYS101"));

        assertEquals("Intro to Programming", map.remove("CS101"));
        assertFalse(map.containsKey("CS101"));
        assertEquals(1, map.size());
        assertNull(map.get("CS101"));
    }

    @Test
    public void testCollisionResolutionAndResizing() {
        // Insert enough items to trigger resizing and collisions
        for (int i = 0; i < 50; i++) {
            map.put("COURSE_" + i, "Course Title " + i);
        }

        assertEquals(50, map.size());

        for (int i = 0; i < 50; i++) {
            assertTrue(map.containsKey("COURSE_" + i));
            assertEquals("Course Title " + i, map.get("COURSE_" + i));
        }

        assertEquals(50, map.values().size());
        assertEquals(50, map.keySet().size());
    }

    @Test
    public void testClearAndIsEmpty() {
        assertTrue(map.isEmpty());
        map.put("ENG101", "English Composition");
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("ENG101"));
    }
}
