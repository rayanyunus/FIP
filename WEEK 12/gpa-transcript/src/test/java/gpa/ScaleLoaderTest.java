package gpa;

import gpa.io.ScaleLoader;
import gpa.model.GradeScale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScaleLoaderTest {
    @Test
    void parsesScaleFromJson() {
        GradeScale s = ScaleLoader.parse(
                "{ \"name\": \"4.0 Scale\", \"max\": 4.0,\n"
                + "  \"grades\": { \"A\": 4.0, \"B\": 3.0, \"F\": 0.0 },\n"
                + "  \"excluded\": [\"W\"] }");
        assertEquals("4.0 Scale", s.name());
        assertEquals(4.0, s.max(), 1e-9);
        assertEquals(3.0, s.pointsFor("B"), 1e-9);
        assertTrue(s.isExcluded("W"));
        assertTrue(s.isValid("F"));
    }

    @Test
    void missingGradesThrows() {
        assertThrows(IllegalArgumentException.class, () -> ScaleLoader.parse("{\"name\":\"x\"}"));
    }
}
