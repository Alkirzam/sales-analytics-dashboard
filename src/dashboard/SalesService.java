package dashboard;

import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.scene.control.Label;

import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles sales data operations such as fetching data from the API, caching,
 * filtering, and exporting to a CSV file.
 */
public class SalesService {

    // Default API endpoint for fetching sales data
    private static final String DEFAULT_API_URL = Config.getApiUrl();

    // Dynamic API endpoint, can be updated at runtime
    private String apiEndpoint = DEFAULT_API_URL;

    // Helper class for managing cached data
    private final DatabaseHelper dbHelper = new DatabaseHelper();

    /**
     * Retrieves the default API URL.
     *
     * @return The default API endpoint as a String.
     */
    public static String getDefaultApiUrl() {
        return DEFAULT_API_URL;
    }

    /**
     * Updates the API endpoint URL for fetching sales data.
     *
     * @param apiEndpoint The new API endpoint URL.
     */
    public void setApiEndpoint(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
    }

    /**
     * Fetches sales data from the API. If the API call fails, it retrieves cached data instead.
     *
     * @param statusLabel A label to update the UI with the current data loading status.
     * @return A list of SalesData objects.
     */
    public List<SalesData> getSalesData(Label statusLabel) {
        try {
            // Set up the API connection
            URL url = new URL(apiEndpoint);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // Parse the JSON response
            InputStreamReader reader = new InputStreamReader(connection.getInputStream());
            Gson gson = new Gson();
            SalesData[] salesDataArray = gson.fromJson(reader, SalesData[].class);
            List<SalesData> salesDataList = Arrays.asList(salesDataArray);

            // Cache the data for offline use
            dbHelper.cacheSalesData(salesDataList);

            // Update UI to indicate success
            Platform.runLater(() -> statusLabel.setText("Data loaded from API"));
            return salesDataList;

        } catch (Exception e) {
            // Handle API failure by falling back to cached data
            e.printStackTrace();
            Platform.runLater(() -> statusLabel.setText("Using offline cache"));
            return dbHelper.getCachedSalesData();
        }
    }

    /**
     * Filters cached sales data based on the given year, region, and model.
     *
     * @param year   The year to filter by (or null for no filtering).
     * @param region The region to filter by (or null for no filtering).
     * @param model  The vehicle model to filter by (or null for no filtering).
     * @return A filtered list of SalesData objects.
     */
    public List<SalesData> filterSalesData(String year, String region, String model) {
        return dbHelper.getFilteredSalesData(year, region, model);
    }

    /**
     * Filters sales data based on a range of years and optional additional attributes (region, model).
     *
     * @param startYear The start year for filtering (inclusive).
     * @param endYear   The end year for filtering (inclusive).
     * @param region    The region to filter by (or null for no filtering).
     * @param model     The model to filter by (or null for no filtering).
     * @return A filtered list of SalesData objects.
     */
    public List<SalesData> filterSalesDataByYearRangeAndAttributes(String startYear, String endYear, String region, String model) {
        return dbHelper.getCachedSalesData().stream()
                .filter(data -> (startYear == null || data.getYear().compareTo(startYear) >= 0) &&
                                (endYear == null || data.getYear().compareTo(endYear) <= 0) &&
                                (region == null || data.getRegion().equals(region)) &&
                                (model == null || data.getModel().equals(model)))
                .collect(Collectors.toList());
    }

    /**
     * Exports the provided sales data to a CSV file.
     *
     * @param salesData The list of SalesData objects to export.
     * @param filePath  The file path where the CSV will be saved.
     * @throws IOException If an error occurs during file writing.
     */
    public void exportToCsv(List<SalesData> salesData, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write the CSV header
            writer.write("Year,Region,Model,Quantity,Quarter\n");

            // Write each sales record
            for (SalesData data : salesData) {
                writer.write(String.format("%s,%s,%s,%d,Q%d\n",
                        data.getYear(),       // Year of the sale
                        data.getRegion(),     // Region of the sale
                        data.getModel(),      // Vehicle model sold
                        data.getQuantity(),   // Quantity sold
                        data.getQuarter()));  // Quarter of the year
            }

            System.out.println("Data successfully exported to " + filePath);
        }
    }
}
