package data_access;

import entity.CallNumber;
import entity.FloorSection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import use_case.find_floor.FindFloorDataAccessInterface;

/**
 * Reads the Robarts floor sections from a CSV file on the classpath
 * e.g. src/main/resources/robarts_floors.csv
 *
 * <p>Expected columns: floor,colour,start,end</p>
 */
public class CsvFloorDataAccessObject implements FindFloorDataAccessInterface {
    public static final String DEFAULT_RESOURCE = "/robarts_floors.csv";
    private static final int COLUMNS = 4;

    private final List<FloorSection> sections;

    /**
     * Loads the default floor data, robarts_floors.csv.
     */
    public CsvFloorDataAccessObject() {
        this(DEFAULT_RESOURCE);
    }

    /**
     * Loads floor data from a CSV resource.
     *
     * @param resourcePath              the resource, e.g "/robarts_floors.csv"
     * @throws UncheckedIOException     if the file is missing or can't be read
     * @throws IllegalArgumentException if a row is badly formated
     */
    public CsvFloorDataAccessObject(String resourcePath) {
        final InputStream stream = CsvFloorDataAccessObject.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new UncheckedIOException(new IOException("Floor data not found: " + resourcePath));
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            this.sections = readSections(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Could nor read floor data: " + resourcePath, e);
        }
    }

    private static List<FloorSection> readSections(BufferedReader reader) throws IOException {
        final List<FloorSection> result = new ArrayList<>();
        reader.readLine(); // skip the header row
        int lineNumber = 1;
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.trim().isEmpty()) {
                continue;
            }
            final String[] parts = line.split(",", -1);
            if (parts.length != COLUMNS) {
                throw new IllegalArgumentException(
                        "Line " + lineNumber + " should have " + COLUMNS + " columns: " + line);
            }
            try {
                result.add(new FloorSection(
                        Integer.parseInt(parts[0].trim()),
                        parts[1].trim(),
                        new CallNumber(parts[2]),
                        new CallNumber(parts[3])));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Line " + lineNumber + " is invalid " + line, e);
            }
        }
        return result;
    }

    @Override
    public List<FloorSection> getFloorSections() {
        return new ArrayList<>(sections);
    }
}
