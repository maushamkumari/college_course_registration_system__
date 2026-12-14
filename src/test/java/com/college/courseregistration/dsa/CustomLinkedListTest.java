package com.college.courseregistration.dsa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CustomLinkedListTest {

    private CustomLinkedList<String> list;

    @BeforeEach
    public void setUp() {
        list = new CustomLinkedList<>();
    }

    @Test
    public void testAddAndGet() {
        assertTrue(list.isEmpty());
        list.add("CS101");
        list.add("MATH101");
        list.add("ENG101");

        assertEquals(3, list.size());
        assertEquals("CS101", list.get(0));
        assertEquals("MATH101", list.get(1));
        assertEquals("ENG101", list.get(2));
    }

    @Test
    public void testRemoveByElement() {
        list.add("CS101");
        list.add("MATH101");
        list.add("ENG101");

        assertTrue(list.remove("MATH101"));
        assertEquals(2, list.size());
        assertFalse(list.contains("MATH101"));
        assertEquals("ENG101", list.get(1));

        // Remove head
        assertTrue(list.remove("CS101"));
        assertEquals(1, list.size());
        assertEquals("ENG101", list.get(0));

        // Remove tail
        assertTrue(list.remove("ENG101"));
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testRemoveAtIndex() {
        list.add("A");
        list.add("B");
        list.add("C");

        assertEquals("B", list.removeAt(1));
        assertEquals(2, list.size());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(1));
    }

    @Test
    public void testAddFirstAndToList() {
        list.add("B");
        list.addFirst("A");
        list.add("C");

        List<String> stdList = list.toList();
        assertEquals(3, stdList.size());
        assertEquals(List.of("A", "B", "C"), stdList);
    }

    @Test
    public void testIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        list.add("CS101");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }
}
