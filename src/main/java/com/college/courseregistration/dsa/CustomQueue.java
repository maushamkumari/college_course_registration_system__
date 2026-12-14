package com.college.courseregistration.dsa;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Custom FIFO (First-In, First-Out) Queue implementation for managing course waiting lists.
 * When a course is at capacity, students join the queue.
 * When a seat is dropped, the head of the queue is dequeued and allocated the seat.
 *
 * @param <E> Element type (e.g. Student, WaitingListEntry, or ID)
 */
public class CustomQueue<E> {

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node<E> front;
    private Node<E> rear;
    private int size;

    public CustomQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /**
     * Enqueues an element to the rear of the queue.
     * Time complexity: O(1)
     */
    public void enqueue(E element) {
        Node<E> newNode = new Node<>(element);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /**
     * Removes and returns the element at the front of the queue.
     * Time complexity: O(1)
     */
    public E dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        E data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    /**
     * Retrieves, but does not remove, the element at the front of the queue.
     * Time complexity: O(1)
     */
    public E peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    /**
     * Checks if the queue contains the specified element.
     */
    public boolean contains(E element) {
        Node<E> current = front;
        while (current != null) {
            if (Objects.equals(current.data, element)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Returns 1-based position in queue (1 = first in line).
     * Returns -1 if not found.
     */
    public int getPosition(E element) {
        Node<E> current = front;
        int position = 1;
        while (current != null) {
            if (Objects.equals(current.data, element)) {
                return position;
            }
            position++;
            current = current.next;
        }
        return -1;
    }

    /**
     * Removes an arbitrary element from the queue (e.g. if a student leaves the waiting list).
     * Time complexity: O(n)
     */
    public boolean remove(E element) {
        if (isEmpty()) {
            return false;
        }

        if (Objects.equals(front.data, element)) {
            dequeue();
            return true;
        }

        Node<E> prev = front;
        Node<E> current = front.next;

        while (current != null) {
            if (Objects.equals(current.data, element)) {
                prev.next = current.next;
                if (current == rear) {
                    rear = prev;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    /**
     * Returns elements in FIFO order as a List.
     */
    public List<E> toList() {
        List<E> list = new ArrayList<>(size);
        Node<E> current = front;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }
}
