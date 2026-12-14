package com.college.courseregistration.dsa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class CustomQueueTest {

    private CustomQueue<String> queue;

    @BeforeEach
    public void setUp() {
        queue = new CustomQueue<>();
    }

    @Test
    public void testFifoOrder() {
        assertTrue(queue.isEmpty());
        queue.enqueue("Student1");
        queue.enqueue("Student2");
        queue.enqueue("Student3");

        assertEquals(3, queue.size());
        assertEquals("Student1", queue.peek());

        assertEquals("Student1", queue.dequeue());
        assertEquals("Student2", queue.dequeue());
        assertEquals("Student3", queue.dequeue());

        assertTrue(queue.isEmpty());
        assertThrows(NoSuchElementException.class, () -> queue.dequeue());
    }

    @Test
    public void testQueuePosition() {
        queue.enqueue("STU1");
        queue.enqueue("STU2");
        queue.enqueue("STU3");

        assertEquals(1, queue.getPosition("STU1"));
        assertEquals(2, queue.getPosition("STU2"));
        assertEquals(3, queue.getPosition("STU3"));
        assertEquals(-1, queue.getPosition("STU999"));
    }

    @Test
    public void testRemoveArbitraryElement() {
        queue.enqueue("STU1");
        queue.enqueue("STU2");
        queue.enqueue("STU3");

        // Remove middle
        assertTrue(queue.remove("STU2"));
        assertEquals(2, queue.size());
        assertEquals(List.of("STU1", "STU3"), queue.toList());

        // Remove head
        assertTrue(queue.remove("STU1"));
        assertEquals(1, queue.size());
        assertEquals("STU3", queue.peek());

        // Remove non-existent
        assertFalse(queue.remove("STU999"));
    }

    @Test
    public void testClear() {
        queue.enqueue("STU1");
        queue.enqueue("STU2");
        queue.clear();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertNull(queue.peek());
    }
}
