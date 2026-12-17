package dashboard;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Handles exporting sales data to a CSV file.
 * Provides functionality to save data in a structured, comma-separated format.
 */
public class ExportService {

    /**
     * Exports a list of sales data to a specified CSV file.
     *
     * @param data     The list of SalesData objects to export.
     * @param filePath The file path where the CSV will be saved.
     * @throws IOException If an error occurs while writing the file.
     */
    public static void exportToCsv(List<SalesData> data, String filePath) throws IOException {
        // Use try-with-resources to ensure the FileWriter is properly closed
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write the CSV header
            writer.append("Year,Region,Model,Quantity,Quarter\n");

            // Write each record in CSV format
            for (SalesData record : data) {
                writer.append(String.format("%s,%s,%s,%d,Q%d\n",
                        record.getYear(),       // Year of the sale
                        record.getRegion(),     // Region of the sale
                        record.getModel(),      // Vehicle model
                        record.getQuantity(),   // Quantity sold
                        record.getQuarter()));  // Quarter of the year
            }
        }
    }
}
