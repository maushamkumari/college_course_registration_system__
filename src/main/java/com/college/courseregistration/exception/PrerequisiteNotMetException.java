package com.college.courseregistration.exception;

import java.util.Set;

public class PrerequisiteNotMetException extends RuntimeException {

    private final Set<String> missingPrerequisites;

    public PrerequisiteNotMetException(String message, Set<String> missingPrerequisites) {
        super(message);
        this.missingPrerequisites = missingPrerequisites;
    }

    public Set<String> getMissingPrerequisites() {
        return missingPrerequisites;
    }
}
