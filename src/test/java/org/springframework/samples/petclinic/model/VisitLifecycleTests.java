package org.springframework.samples.petclinic.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class VisitLifecycleTests {

    @Test
    public void newVisitStartsAsScheduled() {

        Visit visit = new Visit();

        assertEquals(VisitStatus.SCHEDULED, visit.getStatus());
    }

    @Test
    public void scheduledVisitCanBeCompleted() {

    Visit visit = new Visit();

    visit.changeStatus(VisitStatus.COMPLETED);

    assertEquals(VisitStatus.COMPLETED, visit.getStatus());
    }

    @Test
    public void completedVisitCannotBeScheduledAgain() {

    Visit visit = new Visit();

    visit.changeStatus(VisitStatus.COMPLETED);

    try {
        visit.changeStatus(VisitStatus.SCHEDULED);
        fail("Expected InvalidVisitStatusTransitionException");
    } catch (InvalidVisitStatusTransitionException exception) {
        assertEquals(VisitStatus.COMPLETED, visit.getStatus());
        }
    }

    @Test
public void scheduledVisitCanBeCancelled() {

    Visit visit = new Visit();

    visit.changeStatus(VisitStatus.CANCELLED);

    assertEquals(VisitStatus.CANCELLED, visit.getStatus());
}

@Test
public void completedVisitCannotBeCancelled() {

    Visit visit = new Visit();
    visit.changeStatus(VisitStatus.COMPLETED);

    assertTransitionRejected(
        visit, VisitStatus.CANCELLED, VisitStatus.COMPLETED
    );
}

@Test
public void cancelledVisitCannotBeScheduledAgain() {

    Visit visit = new Visit();
    visit.changeStatus(VisitStatus.CANCELLED);

    assertTransitionRejected(
        visit, VisitStatus.SCHEDULED, VisitStatus.CANCELLED
    );
}

@Test
public void cancelledVisitCannotBeCompleted() {

    Visit visit = new Visit();
    visit.changeStatus(VisitStatus.CANCELLED);

    assertTransitionRejected(
        visit, VisitStatus.COMPLETED, VisitStatus.CANCELLED
    );
}

@Test
public void scheduledVisitCanRemainScheduled() {

    Visit visit = new Visit();

    visit.changeStatus(VisitStatus.SCHEDULED);

    assertEquals(VisitStatus.SCHEDULED, visit.getStatus());
}

@Test
public void completedVisitCanRemainCompleted() {

    Visit visit = new Visit();
    visit.changeStatus(VisitStatus.COMPLETED);

    visit.changeStatus(VisitStatus.COMPLETED);

    assertEquals(VisitStatus.COMPLETED, visit.getStatus());
}

@Test
public void cancelledVisitCanRemainCancelled() {

    Visit visit = new Visit();
    visit.changeStatus(VisitStatus.CANCELLED);

    visit.changeStatus(VisitStatus.CANCELLED);

    assertEquals(VisitStatus.CANCELLED, visit.getStatus());
}

@Test
public void nullStatusIsRejected() {

    Visit visit = new Visit();

    try {
        visit.changeStatus(null);
        fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException exception) {
        assertEquals(VisitStatus.SCHEDULED, visit.getStatus());
    }
}

private void assertTransitionRejected(
        Visit visit,
        VisitStatus requestedStatus,
        VisitStatus expectedStatus) {

    try {
        visit.changeStatus(requestedStatus);
        fail("Expected InvalidVisitStatusTransitionException");
    } catch (InvalidVisitStatusTransitionException exception) {
        assertEquals(expectedStatus, visit.getStatus());
    }
}


}
