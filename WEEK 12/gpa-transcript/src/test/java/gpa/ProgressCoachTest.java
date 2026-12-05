package gpa;

import gpa.model.GradeScale;
import gpa.service.ProgressCoach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressCoachTest {
    private final ProgressCoach coach = new ProgressCoach(GradeScale.defaultFivePoint());

    @Test
    void computesRequiredGpa() {
        // 60 units, CGPA 4.0 -> 240 points. Target 4.2 over 12 more units:
        // (4.2 * 72 - 240) / 12 = 5.2 -> unreachable on a 5.0 scale
        assertFalse(coach.advise(60, 240, 4.2, 12).reachable());

        // Target 4.1: (4.1*72 - 240)/12 = 4.6 -> needs A-level average
        ProgressCoach.Advice a = coach.advise(60, 240, 4.1, 12);
        assertTrue(a.reachable());
        assertEquals(4.6, a.requiredGpa(), 1e-9);
        assertEquals("A", a.minimumGrade());
    }

    @Test
    void alreadyAboveTarget() {
        ProgressCoach.Advice a = coach.advise(60, 270, 3.0, 12); // CGPA 4.5, target 3.0
        assertTrue(a.reachable());
        assertEquals(0.0, a.requiredGpa(), 1e-9);
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> coach.advise(60, 240, 4.0, 0));
        assertThrows(IllegalArgumentException.class, () -> coach.advise(60, 240, 6.0, 12));
    }
}
