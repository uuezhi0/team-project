package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CallNumberTest {

  @Test
  void parsesFullCallNumber() {
    CallNumber cn = new CallNumber("PN6728 .P4 S245515 2013");
    assertEquals("PN", cn.getClassLetters());
    assertEquals(6728.0, cn.getClassNumber());
    assertTrue(cn.hasClassNumber());
    assertEquals(List.of("P4", "S245515"), cn.getCutters());
    assertEquals("2013", cn.getRemainder());
  }

  @Test
  void parsesDecimalClassNumberAndCutterWithoutSpace() {
    CallNumber cn = new CallNumber("QA76.73.J38 2018");
    assertEquals("QA", cn.getClassLetters());
    assertEquals(76.73, cn.getClassNumber());
    assertEquals(List.of("J38"), cn.getCutters());
    assertEquals("2018", cn.getRemainder());
  }

  @Test
  void parsesSpaceBetweenLettersAndNumber() {
    CallNumber cn = new CallNumber("QA 76 .J38");
    assertEquals("QA", cn.getClassLetters());
    assertEquals(76.0, cn.getClassNumber());
    assertEquals(List.of("J38"), cn.getCutters());
    assertEquals("", cn.getRemainder());
  }

  @Test
  void parsesClassOnlyValueFromFloorData() {
    CallNumber cn = new CallNumber("DA");
    assertEquals("DA", cn.getClassLetters());
    assertFalse(cn.hasClassNumber());
    assertEquals(0.0, cn.getClassNumber());
    assertTrue(cn.getCutters().isEmpty());
  }

  @Test
  void cleansUpLowercaseAndExtraSpaces() {
    CallNumber cn = new CallNumber("  ps3537   ");
    assertEquals("PS3537", cn.getCode());
    assertEquals("PS", cn.getClassLetters());
    assertEquals(3537.0, cn.getClassNumber());
  }

  @Test
  void getCuttersReturnsCopy() {
    CallNumber cn = new CallNumber("PN6728 .P4 S245515 2013");
    cn.getCutters().clear();
    assertEquals(2, cn.getCutters().size());
  }

  @Test
  void rejectsNull() {
    assertThrows(IllegalArgumentException.class, () -> new CallNumber(null));
  }

  @Test
  void rejectsBlank() {
    assertThrows(IllegalArgumentException.class, () -> new CallNumber("   "));
  }

  @Test
  void rejectsTextWithoutClassLetters() {
    assertThrows(IllegalArgumentException.class, () -> new CallNumber("123"));
  }

  @Test
  void parsesLetterOnlyCutterFromRangeSign() {
    CallNumber cn = new CallNumber("HD 1445 B");
    assertEquals(List.of("B"), cn.getCutters());
    assertEquals("", cn.getRemainder());
  }

  @Test
  void letterOnlyCutterSortsBeforeSameLetterWithDigits() {
    CallNumber sign = new CallNumber("HD 1445 B");
    assertTrue(new CallNumber("HD1445 .A3").compareTo(sign) < 0);
    assertTrue(sign.compareTo(new CallNumber("HD1445 .B5")) < 0);
  }

  @Test
  void doesNotTreatWordAfterCuttersAsCutter() {
    CallNumber cn = new CallNumber("QA76 .J38 SUPPL");
    assertEquals(List.of("J38"), cn.getCutters());
    assertEquals("SUPPL", cn.getRemainder());
  }

  @Test
  void rejectsLettersWithoutClassNumberFollowedByText() {
    // "HELLO" would otherwise parse as class "HEL" with remainder "LO"
    assertThrows(IllegalArgumentException.class, () -> new CallNumber("HELLO"));
    assertThrows(IllegalArgumentException.class, () -> new CallNumber("DA XYZ"));
  }

  private static int compare(String a, String b) {
    return new CallNumber(a).compareTo(new CallNumber(b));
  }

  @Test
  void compareToOrdersClassLettersAlphabetically() {
    assertTrue(compare("D840", "DA1") < 0);
    assertTrue(compare("DA1", "DK1") < 0);
  }

  @Test
  void compareToOrdersClassNumbersAsNumbers() {
    // As text "1050" < "840", but on the shelf 840 comes first
    assertTrue(compare("D840", "D1050") < 0);
    assertTrue(compare("QA76.73", "QA76.9") < 0);
  }

  @Test
  void compareToPutsClassOnlyValueBeforeNumberedOnes() {
    assertTrue(compare("DA", "DA1") < 0);
  }

  @Test
  void compareToOrdersCuttersAsDecimals() {
    // .P35 comes before .P4 because .35 < .4
    assertTrue(compare("PN6728 .P35", "PN6728 .P4") < 0);
  }

  @Test
  void compareToPutsFewerCuttersFirst() {
    assertTrue(compare("PN6728 .P4", "PN6728 .P4 S245515") < 0);
  }

  @Test
  void compareToOrdersByRemainderLast() {
    assertTrue(compare("QA76.73 .J38 2013", "QA76.73 .J38 2018") < 0);
  }

  @Test
  void compareToIsZeroForSameCallNumberAndSymmetric() {
    assertEquals(0, compare("QA76.73 .J38", "qa 76.73  J38"));
    assertTrue(compare("D1050", "D840") > 0);
  }

  @Test
  void sortingPutsCallNumbersInShelfOrder() {
    List<CallNumber> list =
        new ArrayList<>(
            List.of(
                new CallNumber("DA1"),
                new CallNumber("D1050"),
                new CallNumber("PN6728 .P4"),
                new CallNumber("D840"),
                new CallNumber("PN6728 .P35")));
    Collections.sort(list);
    List<String> codes = new ArrayList<>();
    for (CallNumber cn : list) {
      codes.add(cn.getCode());
    }
    assertEquals(List.of("D840", "D1050", "DA1", "PN6728 .P35", "PN6728 .P4"), codes);
  }

  @Test
  void equalsIgnoresCaseAndSpacing() {
    assertEquals(new CallNumber("QA76.73 .J38"), new CallNumber("qa 76.73  J38"));
  }

  @Test
  void equalsIsFalseForDifferentCallNumbers() {
    assertNotEquals(new CallNumber("QA76.73 .J38"), new CallNumber("QA76.73 .J39"));
    assertNotEquals(new CallNumber("QA76.73 .J38"), new CallNumber("QA76.73 .J38 2018"));
  }

  @Test
  void equalsHandlesSameObjectNullAndOtherTypes() {
    CallNumber cn = new CallNumber("QA76.73 .J38");
    assertEquals(cn, cn);
    assertNotEquals(null, cn);
    assertNotEquals("QA76.73 .J38", cn);
  }

  @Test
  void equalCallNumbersHaveEqualHashCodes() {
    CallNumber a = new CallNumber("QA76.73 .J38");
    CallNumber b = new CallNumber("qa 76.73  J38");
    assertEquals(a.hashCode(), b.hashCode());
  }

  @Test
  void hashSetTreatsEqualCallNumbersAsOne() {
    Set<CallNumber> set = new HashSet<>();
    set.add(new CallNumber("QA76.73 .J38"));
    set.add(new CallNumber("qa 76.73  J38"));
    set.add(new CallNumber("PN6728 .P4"));
    assertEquals(2, set.size());
  }

  @Test
  void doesNotTreatVolumeMarkerAsCutter() {
    CallNumber cn = new CallNumber("HF5415 .K67 V 2");
    assertEquals(List.of("K67"), cn.getCutters());
    assertEquals("V 2", cn.getRemainder());
  }
}
