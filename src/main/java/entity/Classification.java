package entity;

/**
 * Represents a subject classification for a library call number.
 * Stores its numerical range, subject, and parent classification.
 */
public class Classification {
    private final String id;
    private final String prefix;
    private final double start;
    private final double end;
    private final String subject;
    private final String parentId;
    private final boolean obsoleteStart;
    private final boolean obsoleteEnd;

    /**
     * Constructor that creates a classification with its range and subject information.
     *
     * @param id the classification's ID
     * @param prefix the class letters, such as "QA"
     * @param start the beginning of the numerical range
     * @param end the end of the numerical range
     * @param subject the subject of the classification
     * @param parentId the ID of its parent classification
     * @param obsoleteStart whether the start of the range is exclusive
     * @param obsoleteEnd whether the end of the range is exclusive
     */
    public Classification(String id,
                          String prefix,
                          double start,
                          double end,
                          String subject,
                          String parentId,
                          boolean obsoleteStart,
                          boolean obsoleteEnd) {
        this.id = id;
        this.prefix = prefix;
        this.start = start;
        this.end = end;
        this.subject = subject;
        this.parentId = parentId;
        this.obsoleteStart = obsoleteStart;
        this.obsoleteEnd = obsoleteEnd;
    }

    /**
     * Getter function to get classification's ID
     * @return ID as a string
     */
    public String getId() {return id;}

    /**
     * Getter function to get classification's prefix
     * @return prefix as a string
     */
    public String getPrefix() {return prefix;}

    /**
     * Getter function to get classification's start numerical range
     * @return start range as a double
     */
    public double getStart() {return start;}

    /**
     * Getter function to get classification's end numerical range
     * @return end range as a double
     */
    public double getEnd() {return end;}

    /**
     * Getter function to get classification's subject
     * @return subject as a string
     */
    public String getSubject() {return subject;}

    /**
     * Getter function to get classification's parent ID
     * @return parentID as a string
     */
    public String getParentId() {return parentId;}

    /**
     * Getter function to get whether classification's start range is inclusive or exclusive
     * @return false for inclusive or true for exclusive
     */
    public boolean isObsoleteStart() {return obsoleteStart;}

    /**
     * Getter function to get whether classification's end range is inclusive or exclusive
     * @return false for inclusive or true for exclusive
     */
    public boolean isObsoleteEnd() {return obsoleteEnd;}

    /**
     * Function that checks whether a number is inside the numerical range.
     *
     * @param number the number to check
     * @return true if the number is inside the range, false otherwise
     */
    public boolean contains(double number) {
        return number >= start && number <= end;
    }

    /**
     * Checks whether both the prefix and range are the same as this classification
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return true if the prefix and number match, false otherwise
     */
    public boolean matches(String prefix, double number) {
        return this.prefix.equals(prefix) && contains(number);
    }
}
