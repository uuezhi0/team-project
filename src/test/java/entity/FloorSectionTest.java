package entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FloorSectionTest {
    private static FloorSection section(String start, String end) {
        return new FloorSection(10, "Yellow", new CallNumber(start), new CallNumber(end));
    }

    @Test
    void containsCallNumberInsideRange() {
        assertTrue(section("DT 450.437 R", "FC").contains(new CallNumber("E 184 .A1")));
    }

    @Test
    void containsStartAndEndThemselves() {
        final FloorSection s = section("HD 1445 B", "HT 151 C");
        assertTrue(s.contains(new CallNumber("HD 1445 B")));
        assertTrue(s.contains(new CallNumber("HT 151 C")));
    }

    @Test
    void classOnlyEndCoversWholeClass() {
        assertTrue(section("DT 450.437 R", "FC").contains(new CallNumber("FC 3061 .B4")));
    }

    @Test
    void classOnlyEndDoesNotCoverLaterClass() {
        assertFalse(section("DT 450.437 R", "FC").contains(new CallNumber("FE 10")));
    }

    @Test
    void shortenedCutterEndCoversLongerCutter() {
        assertTrue(section("G", "HD 1445 B").contains(new CallNumber("HD1445 .B52")));
    }

    @Test
    void shortenedCutterEndDoesNotCoverNextLetter() {
        assertFalse(section("G", "HD 1445 B").contains(new CallNumber("HD1445 .C2")));
    }

    @Test
    void doesNotContainCallNumberBeforeStart() {
        assertFalse(section("HD 1445 B", "HT 151 C").contains(new CallNumber("HD1445 .A3")));
    }
}
