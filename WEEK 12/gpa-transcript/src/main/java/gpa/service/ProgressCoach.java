package gpa.service;

import gpa.model.GradeScale;

import java.util.Locale;

/**
 * Rule-based Progress Coach: "To reach a 4.0 CGPA, what do I need in the next 12 units?"
 */
public final class ProgressCoach {

    public static final class Advice {
        private final boolean reachable;
        private final double requiredGpa;
        private final String minimumGrade;
        private final String message;

        public Advice(boolean reachable, double requiredGpa, String minimumGrade, String message) {
            this.reachable = reachable;
            this.requiredGpa = requiredGpa;
            this.minimumGrade = minimumGrade;
            this.message = message;
        }

        public boolean reachable() { return reachable; }

        public double requiredGpa() { return requiredGpa; }

        public String minimumGrade() { return minimumGrade; }

        public String message() { return message; }
    }

    private final GradeScale scale;

    public ProgressCoach(GradeScale scale) {
        this.scale = scale;
    }

    public Advice advise(double currentUnits, double currentQualityPoints,
                         double targetCgpa, double nextUnits) {
        if (nextUnits <= 0) {
            throw new IllegalArgumentException("Next-term units must be greater than 0.");
        }
        if (targetCgpa < 0 || targetCgpa > scale.max()) {
            throw new IllegalArgumentException(
                    String.format(Locale.ROOT, "Target CGPA must be between 0 and %.2f.", scale.max()));
        }

        double required = (targetCgpa * (currentUnits + nextUnits) - currentQualityPoints) / nextUnits;

        if (required > scale.max() + 1e-9) {
            double bestPossible = (currentQualityPoints + scale.max() * nextUnits) / (currentUnits + nextUnits);
            return new Advice(false, required, null, String.format(Locale.ROOT,
                    "A %.2f CGPA is not reachable in %.1f units. Even straight %.1fs would give %.2f.",
                    targetCgpa, nextUnits, scale.max(), bestPossible));
        }
        if (required <= 0) {
            return new Advice(true, 0.0, scale.lowestGradeAtLeast(0), String.format(Locale.ROOT,
                    "You already meet a %.2f CGPA; any passing result in the next %.1f units keeps you there.",
                    targetCgpa, nextUnits));
        }
        String grade = scale.lowestGradeAtLeast(required);
        return new Advice(true, required, grade, String.format(Locale.ROOT,
                "To reach %.2f CGPA you need a GPA of at least %.2f over the next %.1f units (average grade of %s or better).",
                targetCgpa, required, nextUnits, grade));
    }
}
