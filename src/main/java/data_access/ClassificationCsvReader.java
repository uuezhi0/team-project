package data_access;

import entity.Classification;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ClassificationCsvReader {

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

                String[] columns = line.split(",", -1);
                int n = columns.length;

                if (n < 8) {
                    throw new IOException("Invalid CSV row: " + line);
                }

                Classification classification = new Classification(
                        columns[0],
                        columns[1],
                        columns[2].isEmpty() ? Double.NaN : Double.parseDouble(columns[2]),
                        columns[3].isEmpty() ? Double.NaN : Double.parseDouble(columns[3]),
                        String.join(",", Arrays.copyOfRange(columns, 4, n - 3)),
                        columns[n - 3],
                        Boolean.parseBoolean(columns[n - 2]),
                        Boolean.parseBoolean(columns[n - 1])
                );

                classifications.add(classification);
            }
        }

        return classifications;
    }
}
