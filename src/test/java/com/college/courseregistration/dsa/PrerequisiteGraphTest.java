package com.college.courseregistration.dsa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PrerequisiteGraphTest {

    private PrerequisiteGraph graph;

    @BeforeEach
    public void setUp() {
        graph = new PrerequisiteGraph();
    }

    @Test
    public void testDirectAndAllPrerequisites() {
        // CS301 requires CS201, CS201 requires CS101
        graph.addPrerequisite("CS201", "CS101");
        graph.addPrerequisite("CS301", "CS201");
        // CS301 also directly requires MATH101
        graph.addPrerequisite("CS301", "MATH101");

        // Direct prerequisites for CS301: CS201, MATH101
        Set<String> direct = graph.getDirectPrerequisites("CS301");
        assertEquals(Set.of("CS201", "MATH101"), direct);

        // All prerequisites for CS301 (via BFS traversal): CS201, MATH101, CS101
        Set<String> all = graph.getAllPrerequisites("CS301");
        assertEquals(Set.of("CS101", "CS201", "MATH101"), all);
    }

    @Test
    public void testCycleDetectionDFS() {
        graph.addPrerequisite("CS201", "CS101");
        graph.addPrerequisite("CS301", "CS201");

        // Attempting to make CS101 require CS301 would create cycle CS101 -> CS301 -> CS201 -> CS101
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            graph.addPrerequisite("CS101", "CS301");
        });

        assertTrue(ex.getMessage().contains("Circular prerequisite detected"));
        assertFalse(graph.hasCycle()); // Edge was reverted
    }

    @Test
    public void testSelfPrerequisiteRejected() {
        assertThrows(IllegalArgumentException.class, () -> {
            graph.addPrerequisite("CS101", "CS101");
        });
    }

    @Test
    public void testArePrerequisitesMet() {
        graph.addPrerequisite("CS201", "CS101");
        graph.addPrerequisite("CS301", "CS201");

        // Student with no courses
        assertFalse(graph.arePrerequisitesMet("CS301", Collections.emptySet()));

        // Student with only CS101
        assertFalse(graph.arePrerequisitesMet("CS301", Set.of("CS101")));
        assertEquals(Set.of("CS201"), graph.getMissingPrerequisites("CS301", Set.of("CS101")));

        // Student with CS101 and CS201
        assertTrue(graph.arePrerequisitesMet("CS301", Set.of("CS101", "CS201")));
        assertTrue(graph.getMissingPrerequisites("CS301", Set.of("CS101", "CS201")).isEmpty());

        // Course with no prerequisites
        assertTrue(graph.arePrerequisitesMet("CS101", Collections.emptySet()));
    }

    @Test
    public void testTopologicalSort() {
        graph.addPrerequisite("CS201", "CS101");
        graph.addPrerequisite("CS301", "CS201");
        graph.addPrerequisite("CS201", "MATH101");

        List<String> order = graph.getTopologicalSort();

        // Verify order: prerequisites must appear before their dependents
        int idxCS101 = order.indexOf("CS101");
        int idxMATH101 = order.indexOf("MATH101");
        int idxCS201 = order.indexOf("CS201");
        int idxCS301 = order.indexOf("CS301");

        assertTrue(idxCS101 < idxCS201);
        assertTrue(idxMATH101 < idxCS201);
        assertTrue(idxCS201 < idxCS301);
    }
}
