
package com.placement.bugassistant.model;

public enum BugStatus {

    // Bug reported, developer has not started
    OPEN,

    // Developer is fixing the bug
    IN_PROGRESS,

    // Developer has completed the fix
    COMPLETED,

    // Existing compatibility status
    READY_FOR_TESTING,

    // Tester confirms that the bug is fixed
    RESOLVED,

    // Tester finds that the bug still exists
    NOT_RESOLVED,

    // Bug returned to developer for another fix
    REOPENED,

    // Bug finally closed
    CLOSED
}
