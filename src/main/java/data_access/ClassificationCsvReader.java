package data_access;

import entity.Classification;
import use_case.call_number_classification.ClassificationDataAccessInterface;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Reads the classification CSV file and creates Classification objects.
 */
public class ClassificationCsvReader implements ClassificationDataAccessInterface{

    private final List<Classification> classifications;

    /**
     * Creates a reader and loads classifications from the CSV.
     *
     * @throws IOException if the CSV cannot be read
     */
    public ClassificationCsvReader() throws IOException {
        this.classifications = load();
    }

    /**
     * Gets the classifications loaded from the CSV.
     *
     * @return a list of classifications
     */
    @Override
    public List<Classification> getAllClassifications() {
        return classifications;
    }

    /**
     * Reads all classifications from the CSV file.
     *
     * @return a list of classifications from the file
     * @throws IOException if the file cannot be found or read
     */
    public static List<Classification> load() throws IOException {
        List<Classification> classifications = new ArrayList<>();

        InputStream file = ClassificationCsvReader.class.getResourceAsStream("/classifications.csv");

        if (file == null) {
            throw new IOException("CSV file not found");
        }

        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8.name())) {
            scanner.nextLine(); // Skip the header

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                // Keep empty columns when splitting CSV rows
                String[] columns = line.split(",", -1);

                if (columns.length != 8) {
                    throw new IOException("Invalid CSV row: " + line);
                }

                Classification classification = new Classification(
                        columns[0],
                        columns[1],
                        columns[2].isEmpty() ? Double.NaN : Double.parseDouble(columns[2]),
                        columns[3].isEmpty() ? Double.NaN : Double.parseDouble(columns[3]),
                        columns[4],
                        columns[5],
                        Boolean.parseBoolean(columns[6]),
                        Boolean.parseBoolean(columns[7])
                );

                classifications.add(classification);
            }
        }

        return classifications;
    }
}
