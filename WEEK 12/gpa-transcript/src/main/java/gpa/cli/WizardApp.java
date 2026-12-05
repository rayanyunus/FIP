package gpa.cli;

import gpa.io.CsvReader;
import gpa.io.ScaleLoader;
import gpa.io.TranscriptWriter;
import gpa.model.Course;
import gpa.model.GradeScale;
import gpa.model.SemesterSummary;
import gpa.service.GpaCalculator;
import gpa.service.ProgressCoach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Interactive CLI wizard: load scale -> import CSV -> summaries -> coach / preview / export. */
public final class WizardApp {
    private final Scanner in = new Scanner(System.in);

    private GradeScale scale;
    private List<Course> courses;
    private String studentName = "Student Name";
    private String studentId = "N/A";
    private String programme = "N/A";

    public static void main(String[] args) {
        new WizardApp().run();
    }

    private void run() {
        System.out.println("=== GPA & Transcript Draft Generator ===\n");
        loadScale();
        loadResults();
        collectStudentInfo();
        showSummaries();
        menu();
        System.out.println("Goodbye!");
    }

    // ---------- steps ----------

    private void loadScale() {
        while (true) {
            String p = ask("Grading scale JSON path (Enter for built-in 5.0 scale)", "");
            if (p.isEmpty()) {
                scale = GradeScale.defaultFivePoint();
                break;
            }
            try {
                scale = ScaleLoader.load(Path.of(p));
                break;
            } catch (IOException | RuntimeException e) {
                System.out.println("  Could not load scale: " + e.getMessage());
            }
        }
        System.out.println("  Using: " + scale.name() + " (max " + fmt(scale.max()) + ")\n");
    }

    private void loadResults() {
        while (true) {
            String p = ask("Results CSV path", "data/sample_results.csv");
            try {
                CsvReader.ReadResult r = CsvReader.read(Path.of(p), scale);
                if (r.hasErrors()) {
                    System.out.println("\n  " + r.errors().size() + " row(s) were skipped:");
                    r.errors().forEach(e -> System.out.println("   - " + e));
                    if (!askYesNo("  Continue with the " + r.courses().size() + " valid course(s)?", true)) {
                        continue;
                    }
                }
                if (r.courses().isEmpty()) {
                    System.out.println("  No valid courses found. Try another file.");
                    continue;
                }
                courses = r.courses();
                System.out.println("  Imported " + courses.size() + " course(s).\n");
                return;
            } catch (IOException e) {
                System.out.println("  Could not read file: " + e.getMessage());
            }
        }
    }

    private void collectStudentInfo() {
        studentName = ask("Student name", studentName);
        studentId = ask("Student ID / matric number", studentId);
        programme = ask("Programme", programme);
        System.out.println();
    }

    private void showSummaries() {
        GpaCalculator calc = new GpaCalculator(scale);
        List<SemesterSummary> sums = calc.summaries(courses);
        System.out.println(String.format("%-18s %7s %7s %7s %9s %7s",
                "SEMESTER", "UNITS", "GPA", "CUM.UNI", "CUM.PTS", "CGPA"));
        System.out.println("-".repeat(62));
        for (SemesterSummary s : sums) {
            System.out.println(String.format(Locale.ROOT, "%-18s %7.1f %7.2f %7.1f %9.2f %7.2f",
                    s.semester(), s.units(), s.gpa(), s.cumulativeUnits(),
                    s.cumulativeQualityPoints(), s.cgpa()));
        }
        System.out.println();
    }

    private void menu() {
        while (true) {
            System.out.println("What next?");
            System.out.println("  1) Progress Coach (target CGPA)");
            System.out.println("  2) Preview transcript");
            System.out.println("  3) Export transcript to file");
            System.out.println("  4) Show semester summaries again");
            System.out.println("  5) Quit");
            String choice = ask("Choose", "2");
            switch (choice) {
                case "1":
                    coach();
                    break;
                case "2":
                    System.out.println("\n" + buildTranscript() + "\n");
                    break;
                case "3":
                    export();
                    break;
                case "4":
                    showSummaries();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("  Please enter 1-5.\n");
            }
        }
    }

    private void coach() {
        GpaCalculator calc = new GpaCalculator(scale);
        double units = calc.countedUnits(courses);
        double points = calc.qualityPoints(courses);
        System.out.println(String.format(Locale.ROOT, "\nCurrent CGPA: %.2f over %.1f units.", calc.cgpa(courses), units));
        try {
            double target = askDouble("Target CGPA", scale.max());
            double next = askDouble("Units you will take next term", 12);
            ProgressCoach.Advice a = new ProgressCoach(scale).advise(units, points, target, next);
            System.out.println("\n  " + a.message() + "\n");
        } catch (IllegalArgumentException e) {
            System.out.println("  " + e.getMessage() + "\n");
        }
    }

    private void export() {
        String out = ask("Output file", "output/transcript.txt");
        Path path = Path.of(out);
        if (Files.exists(path) && !askYesNo("  " + out + " exists. Overwrite?", false)) {
            System.out.println("  Cancelled.\n");
            return;
        }
        try {
            TranscriptWriter.write(path, buildTranscript());
            System.out.println("  Saved to " + path.toAbsolutePath() + "\n");
        } catch (IOException e) {
            System.out.println("  Could not write file: " + e.getMessage() + "\n");
        }
    }

    private String buildTranscript() {
        List<SemesterSummary> sums = new GpaCalculator(scale).summaries(courses);
        return TranscriptWriter.render(studentName, studentId, programme, courses, sums, scale);
    }

    // ---------- input helpers ----------

    private String ask(String prompt, String def) {
        System.out.print(prompt + (def.isEmpty() ? "" : " [" + def + "]") + ": ");
        if (!in.hasNextLine()) {
            throw new IllegalStateException("Input ended unexpectedly.");
        }
        String s = in.nextLine().trim();
        return s.isEmpty() ? def : s;
    }

    private boolean askYesNo(String prompt, boolean def) {
        while (true) {
            String s = ask(prompt + " (y/n)", def ? "y" : "n").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("  Please answer y or n.");
        }
    }

    private double askDouble(String prompt, double def) {
        while (true) {
            String s = ask(prompt, fmt(def));
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("  '" + s + "' is not a number.");
            }
        }
    }

    private static String fmt(double d) {
        return String.format(Locale.ROOT, "%.2f", d);
    }
}
