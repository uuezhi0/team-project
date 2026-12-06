package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A Library of Congress call number, split into its parts. For example.
 * PN6728 .P4 S245515 2013" has class letters "PN", class number 6728,
 * cutters ["P4", "S245515"] and remainder "2013"
 */

public class CallNumber implements Comparable<CallNumber> {
  // Matches the start of a call number
  //  ([A-Z]{1,3})        class letters, eg "PN"
  //  \s*                 optional space, e.g. "PN 6728" or "PN6728"
  //  (\d+(\.\d+)?)?      optional class number, e.g. "76" or "76.73"
  //  (.*)                everything after, parsed below as cutters

  private static final Pattern CLASS_PART =
          Pattern.compile("^([A-Z]{1,3})\\s*(\\d+(\\.\\d+)?)?(.*)$");

  // Matches one cutter at the front of the text
  //   \.?\s*              optional dot and space, e.g. "P4" or " P4"
  //   ([A-Z])             the cutter letter
  //   (\d+|(?=\s|$))      the cutter digits, or none if the letter stands alone,
  //                       e.g. the "B" in "HD 1445 B" on a range-end sign
  //   (.*)                everything after, checked for another cutter

  private static final Pattern CUTTER =
          Pattern.compile("^\\.?\\s*([A-Z])(\\d+|(?=\\s|$))(.*)$");
  // LC call numbers have at most three cutters.
  private static final int MAX_CUTTERS = 3;

  private final String code;             // "PN6728 .P4 S245515 2013"
  private final String classLetters;     // "PN"
  private final double classNumber;      // 6728
  private final boolean hasClassNumber;  // false for class-only values like "DA"
  private final List<String> cutters;            // ["P4", "S245515"]
  private final String remainder;        // "2013"

  /**
   * Parses a call number into its part
   *
   * @param text the call number, e.g. ""PN6728 .P4 S245515 2013" or "DA"
   * @throws IllegalArgumentException if text is missing or not a valid call number
   */


  public CallNumber(String text) {
    // Step 1: reject null or blank input
    if (text == null || text.trim().isEmpty()) {
      throw new IllegalArgumentException("Call number is missing.");
    }

    // Step 2: clean up the text. Trim the ends, make it uppercase,
    // and collapse repeated spaces into one
    final String normalized = text.trim().toUpperCase().replaceAll("\\s+", " ");

    // Step 3: match the class letters and number; reject anything else
    final Matcher classMatch = CLASS_PART.matcher(normalized);
    if (!classMatch.matches()) {
      throw new IllegalArgumentException(
              "Not a valid call number: " + text + " (example: PN6728 .P4 S245515 2013)");
    }
    this.code = normalized;

    // Step 4: save the class letters
    this.classLetters = classMatch.group(1);

    // Step 5: turn the class number into a double. Class-only values like "DA" have no number so use 0
    this.hasClassNumber = classMatch.group(2) != null;
    if (hasClassNumber) {
      this.classNumber = Double.parseDouble(classMatch.group(2));
    } else {
      this.classNumber = 0;
    }

    // A class-only value like "DA" must be just the letters. Anything after them
    // means it isn't a call number, e.g. "HELLO" would be "HEL" followed by "LO"
    if (!hasClassNumber && !classMatch.group(4).trim().isEmpty()) {
      throw new IllegalArgumentException(
              "Not a valid call number: " + text + " (example: PN6728 .P4 S245515 2013)");
    }

    // Step 6: take the cutters off the front of the rest, one at a time, until there are none left
    // ( or we reach the maximum )
    this.cutters = new ArrayList<>();
    String rest = classMatch.group(4).trim();
    Matcher cutterMatch = CUTTER.matcher(rest);
    while (cutters.size() < MAX_CUTTERS && cutterMatch.matches()) {
      cutters.add (cutterMatch.group(1) + cutterMatch.group(2));
      rest = cutterMatch.group(3).trim();
      cutterMatch = CUTTER.matcher(rest);
    }

    // Step 7; whatever is left (year, volume, copy is the remainder
    this.remainder = rest;

  }

  /**
   * Returns the cleaned up call number
   *
   * @return the call number in uppercase with single spaces
   *
   */
  public String getCode() {

    return code;
  }

  /**
   * Returns the class letters
   *
   * @return the class letters, e.g. "PN"
   */
  public String getClassLetters () {

    return classLetters;
  }

  /**
   * Returns the class number, or 0 if the call number has none
   *
   * @return the class e.g. 6728
   */
  public double getClassNumber() {

    return classNumber;
  }

  /**
   * Return whether this call number has a class number
   *
   * @return false for class-only class numbers like "DA" or "FC"
   */
  public boolean hasClassNumber() {

    return hasClassNumber;
  }

  /**
   * Returns a copy of the cutters, so callers can't change this call number
   *
   * @return the cutters in order e.g ["P4", "S245515"]
   *
   */
  public List<String> getCutters() {

    return new ArrayList<>(cutters);
  }

  /**
   * Returns whatever follows the cutters such as a year or volume
   *
   * @return the remainder, or an empty string if there is none
   */
  public String getRemainder() {

    return remainder;
  }


  /**
   * Compares this call number with another in shelf order
   *
   * @param other the call number to compare with
   * @return a negative number if this comes first on the shelf
   * 0 if they are the same, or a positive number if this comes after
   */
  @Override
  public int compareTo(CallNumber other) {
    // Step 1L compare class letters, e.g "D" < "DA < "DK"
    int result = classLetters.compareTo(other.classLetters);
    if (result != 0) {
      return result;
    }

    //  Step 2: compare class numbers as numbers, so 840 < 1040
    // (class-only values like "DA" have 0, so they come first)
    result = Double.compare(classNumber, other.classNumber);
    if (result != 0) {
      return result;
    }

    // Step 3: compare cutters one pair at a time
    // Cutter digits are decimals so "P35" < "P4" (.35 < .4)
    // which is the same order String's compareTo gives
    final int shared = Math.min(cutters.size(), other.cutters.size());
    for (int i = 0; i < shared; i++) {
      result = cutters.get(i).compareTo(other.cutters.get(i));
      if (result != 0) {
        return result;
      }
    }

    // Step 4: if all shared cutters match, fewer cutters comes first
    result = Integer.compare(cutters.size(), other.cutters.size());
    if (result != 0) {
      return result;
    }

    // Step 5: last compare the remainder (year, volume, copy)
    return remainder.compareTo(other.remainder);
  }

  /**
   * Returns whether o is a CallNumber in the same shelf position as this one
   *
   * @param o the object to compare with
   * @return true if o is a CallNumber and compareTo gives 0
   */
  @Override
  public boolean equals (Object o) {
    // Step 1: same object, so equal
    if (this == o) {
      return true;
    }

    // Step 2: null or not a CallNumber, so not equal
    if (!( o instanceof CallNumber)) {
      return false;
    }
    // Step 3: equal exactly when compareTO says they're in the same spot
    return compareTo((CallNumber) o) == 0;
  }

  /**
   * Returns a hash code that matches equals: equal call numbers give the same value
   *
   * @return a hash code built from the same parts compareTo uses
   */
  @Override
  public int hashCode() {
    return Objects.hash(classLetters, classNumber, cutters, remainder);
  }

  @Override
  public String toString(){
    return code;
  }
}
