package gpa;

import gpa.io.CsvReader;
import gpa.model.GradeScale;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvReaderTest {
    private final GradeScale scale = GradeScale.defaultFivePoint();

    @Test
    void readsValidRowsAndSkipsHeader() {
        CsvReader.ReadResult r = CsvReader.parse(List.of(
                "semester,code,title,units,grade",
                "Y1S1,csc101,Intro to Computing,3,a"), scale);
        assertEquals(1, r.courses().size());
        assertEquals("CSC101", r.courses().get(0).code());
        assertEquals("A", r.courses().get(0).grade());
        assertTrue(r.errors().isEmpty());
    }

    @Test
    void rejectsInvalidGradeSymbol() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("Y1S1,CSC101,Intro,3,Q"), scale);
        assertEquals(0, r.courses().size());
        assertTrue(r.errors().get(0).contains("invalid grade symbol"));
    }

    @Test
    void rejectsMissingUnits() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("Y1S1,CSC101,Intro,,A"), scale);
        assertEquals(0, r.courses().size());
        assertTrue(r.errors().get(0).contains("missing credit units"));
    }

    @Test
    void rejectsNonNumericAndNonPositiveUnits() {
        CsvReader.ReadResult r = CsvReader.parse(List.of(
                "Y1S1,CSC101,Intro,abc,A",
                "Y1S1,CSC102,Intro,0,A"), scale);
        assertEquals(0, r.courses().size());
        assertEquals(2, r.errors().size());
    }

    @Test
    void rejectsShortRows() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("Y1S1,CSC101,Intro"), scale);
        assertTrue(r.hasErrors());
    }

    @Test
    void quotedTitleMayContainComma() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("Y1S1,CSC101,\"Data, Logic\",3,B"), scale);
        assertEquals("Data, Logic", r.courses().get(0).title());
    }

    @Test
    void ignoresBlankAndCommentLines() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("", "# note", "Y1S1,CSC101,Intro,3,B"), scale);
        assertEquals(1, r.courses().size());
        assertTrue(r.errors().isEmpty());
    }

    @Test
    void acceptsExcludedSymbols() {
        CsvReader.ReadResult r = CsvReader.parse(List.of("Y1S1,CSC101,Intro,3,W"), scale);
        assertEquals(1, r.courses().size());
    }
}
