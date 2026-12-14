package com.college.courseregistration.dsa;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Directed Graph data structure for course prerequisites validation.
 * Uses:
 * - DFS (Depth-First Search) for cycle detection (preventing circular prerequisite chains).
 * - BFS (Breadth-First Search) for transitive prerequisite resolution and validation.
 * - Kahn's Algorithm for topological ordering of academic curriculums.
 */
public class PrerequisiteGraph {

    // Maps courseCode -> Set of direct prerequisite courses needed
    // e.g. "CS201" -> ["CS101", "MATH101"]
    private final Map<String, Set<String>> prerequisiteMap;

    // Maps courseCode -> Set of courses that depend on it
    // e.g. "CS101" -> ["CS201"]
    private final Map<String, Set<String>> dependentMap;

    // All registered course codes
    private final Set<String> courses;

    public PrerequisiteGraph() {
        this.prerequisiteMap = new HashMap<>();
        this.dependentMap = new HashMap<>();
        this.courses = new HashSet<>();
    }

    /**
     * Registers a course in the graph.
     */
    public synchronized void addCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return;
        }
        String code = courseCode.toUpperCase().trim();
        courses.add(code);
        prerequisiteMap.putIfAbsent(code, new LinkedHashSet<>());
        dependentMap.putIfAbsent(code, new LinkedHashSet<>());
    }

    /**
     * Adds a prerequisite dependency: courseCode requires prerequisiteCode.
     * Throws IllegalArgumentException if adding this edge creates a circular prerequisite cycle.
     */
    public synchronized void addPrerequisite(String courseCode, String prerequisiteCode) {
        if (courseCode == null || prerequisiteCode == null) {
            throw new IllegalArgumentException("Course codes cannot be null");
        }
        String course = courseCode.toUpperCase().trim();
        String prereq = prerequisiteCode.toUpperCase().trim();

        if (course.equals(prereq)) {
            throw new IllegalArgumentException("A course cannot be a prerequisite of itself: " + course);
        }

        addCourse(course);
        addCourse(prereq);

        // Temporarily add edge to test for cycles
        prerequisiteMap.get(course).add(prereq);
        dependentMap.get(prereq).add(course);

        if (hasCycle()) {
            // Revert edge
            prerequisiteMap.get(course).remove(prereq);
            dependentMap.get(prereq).remove(course);
            throw new IllegalArgumentException("Circular prerequisite detected! Cannot add prerequisite "
                    + prereq + " for " + course);
        }
    }

    /**
     * Retrieves direct prerequisites for a course.
     */
    public synchronized Set<String> getDirectPrerequisites(String courseCode) {
        if (courseCode == null) return Collections.emptySet();
        Set<String> prereqs = prerequisiteMap.get(courseCode.toUpperCase().trim());
        return prereqs != null ? new LinkedHashSet<>(prereqs) : Collections.emptySet();
    }

    /**
     * Uses BFS (Breadth-First Search) to compute all direct and transitive prerequisites
     * for a given course.
     * Time complexity: O(V + E)
     */
    public synchronized Set<String> getAllPrerequisites(String courseCode) {
        if (courseCode == null) return Collections.emptySet();
        String start = courseCode.toUpperCase().trim();

        Set<String> visited = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            Set<String> direct = prerequisiteMap.getOrDefault(current, Collections.emptySet());
            for (String p : direct) {
                if (!visited.contains(p)) {
                    visited.add(p);
                    queue.add(p);
                }
            }
        }

        // Remove the course itself, keeping only prerequisites
        visited.remove(start);
        return visited;
    }

    /**
     * Validates whether all direct and transitive prerequisites for a course
     * are present in the student's completed/passed courses.
     */
    public synchronized boolean arePrerequisitesMet(String courseCode, Set<String> completedCourses) {
        Set<String> allRequired = getAllPrerequisites(courseCode);
        if (allRequired.isEmpty()) {
            return true;
        }
        if (completedCourses == null || completedCourses.isEmpty()) {
            return false;
        }

        Set<String> completedUpper = new HashSet<>();
        for (String c : completedCourses) {
            if (c != null) completedUpper.add(c.toUpperCase().trim());
        }

        return completedUpper.containsAll(allRequired);
    }

    /**
     * Returns the set of prerequisites that the student is missing for a course.
     */
    public synchronized Set<String> getMissingPrerequisites(String courseCode, Set<String> completedCourses) {
        Set<String> allRequired = getAllPrerequisites(courseCode);
        if (allRequired.isEmpty()) {
            return Collections.emptySet();
        }

        Set<String> completedUpper = new HashSet<>();
        if (completedCourses != null) {
            for (String c : completedCourses) {
                if (c != null) completedUpper.add(c.toUpperCase().trim());
            }
        }

        Set<String> missing = new LinkedHashSet<>(allRequired);
        missing.removeAll(completedUpper);
        return missing;
    }

    /**
     * Cycle detection using DFS (Depth-First Search) with 3-color graph marking:
     * WHITE (0) = unvisited
     * GRAY (1) = visiting (currently in recursion stack)
     * BLACK (2) = fully explored
     * Time complexity: O(V + E)
     */
    public synchronized boolean hasCycle() {
        Map<String, Integer> state = new HashMap<>(); // 0: WHITE, 1: GRAY, 2: BLACK
        for (String node : courses) {
            state.put(node, 0);
        }

        for (String node : courses) {
            if (state.get(node) == 0) {
                if (dfsCheckCycle(node, state)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCheckCycle(String current, Map<String, Integer> state) {
        state.put(current, 1); // Mark as visiting (GRAY)

        Set<String> neighbors = prerequisiteMap.getOrDefault(current, Collections.emptySet());
        for (String next : neighbors) {
            Integer nextState = state.getOrDefault(next, 0);
            if (nextState == 1) {
                // Back-edge detected -> Cycle found!
                return true;
            }
            if (nextState == 0 && dfsCheckCycle(next, state)) {
                return true;
            }
        }

        state.put(current, 2); // Mark as visited (BLACK)
        return false;
    }

    /**
     * Topological Sort using Kahn's Algorithm (BFS).
     * Returns a valid academic progression sequence where prerequisites always precede dependent courses.
     */
    public synchronized List<String> getTopologicalSort() {
        if (hasCycle()) {
            throw new IllegalStateException("Cannot compute topological sort: cycle detected in prerequisites");
        }

        Map<String, Integer> inDegree = new HashMap<>();
        for (String node : courses) {
            inDegree.put(node, 0);
        }

        // inDegree in this context represents how many prerequisites 'node' requires
        for (String node : courses) {
            inDegree.put(node, prerequisiteMap.getOrDefault(node, Collections.emptySet()).size());
        }

        Queue<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            order.add(current);

            // For every course that depends on 'current', reduce its needed prerequisites
            for (String dependent : dependentMap.getOrDefault(current, Collections.emptySet())) {
                int degree = inDegree.get(dependent) - 1;
                inDegree.put(dependent, degree);
                if (degree == 0) {
                    queue.add(dependent);
                }
            }
        }

        return order;
    }

    public synchronized Set<String> getCourses() {
        return new HashSet<>(courses);
    }

    public synchronized void clear() {
        courses.clear();
        prerequisiteMap.clear();
        dependentMap.clear();
    }
}
