package gpa;

import gpa.model.Course;
import gpa.model.GradeScale;
import gpa.model.SemesterSummary;
import gpa.service.GpaCalculator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GpaCalculatorTest {
    private final GradeScale scale = GradeScale.defaultFivePoint();
    private final GpaCalculator calc = new GpaCalculator(scale);

    private static Course c(String sem, String code, double units, String grade) {
        return new Course(sem, code, code + " title", units, grade);
    }

    @Test
    void gpaIsCreditWeighted() {
        // (3*5 + 1*2) / 4 = 4.25
        List<Course> cs = List.of(c("S1", "AAA101", 3, "A"), c("S1", "BBB101", 1, "D"));
        assertEquals(4.25, calc.gpa(cs), 1e-9);
    }

    @Test
    void emptyListGivesZero() {
        assertEquals(0.0, calc.gpa(List.of()), 1e-9);
    }

    @Test
    void excludedGradesDoNotCount() {
        List<Course> cs = List.of(c("S1", "AAA101", 3, "B"), c("S1", "BBB101", 3, "W"));
        assertEquals(4.0, calc.gpa(cs), 1e-9);
        assertEquals(3.0, calc.countedUnits(cs), 1e-9);
    }

    @Test
    void gradeLookupIsCaseInsensitive() {
        assertEquals(5.0, scale.pointsFor("a"), 1e-9);
    }

    @Test
    void unknownGradeThrows() {
        assertThrows(IllegalArgumentException.class, () -> scale.pointsFor("Z"));
    }

    @Test
    void summariesCarryRunningCgpa() {
        List<Course> cs = List.of(
                c("S1", "AAA101", 4, "A"),   // 20 pts / 4 units -> GPA 5.0
                c("S2", "BBB101", 4, "C"));  // 12 pts / 4 units -> GPA 3.0, CGPA 32/8 = 4.0
        List<SemesterSummary> sums = calc.summaries(cs);

        assertEquals(2, sums.size());
        assertEquals(5.0, sums.get(0).gpa(), 1e-9);
        assertEquals(5.0, sums.get(0).cgpa(), 1e-9);
        assertEquals(3.0, sums.get(1).gpa(), 1e-9);
        assertEquals(4.0, sums.get(1).cgpa(), 1e-9);
        assertEquals(8.0, sums.get(1).cumulativeUnits(), 1e-9);
    }

    @Test
    void summariesKeepFirstAppearanceOrder() {
        List<Course> cs = List.of(c("Y2", "A1", 2, "A"), c("Y1", "B1", 2, "B"), c("Y2", "C1", 2, "C"));
        List<SemesterSummary> sums = calc.summaries(cs);
        assertEquals("Y2", sums.get(0).semester());
        assertEquals("Y1", sums.get(1).semester());
    }

    @Test
    void semesterOfOnlyWithdrawnCoursesHasZeroGpa() {
        List<SemesterSummary> sums = calc.summaries(List.of(c("S1", "AAA101", 3, "W")));
        assertEquals(0.0, sums.get(0).gpa(), 1e-9);
    }
}
