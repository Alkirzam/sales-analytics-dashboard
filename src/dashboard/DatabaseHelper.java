package dashboard;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles caching, filtering, and persistence of sales data.
 * Provides offline access and efficient querying of cached data.
 */
public class DatabaseHelper {

    // Path to the local cache file
    private static final String CACHE_FILE_PATH = "sales_data_cache.json";

    // In-memory storage of cached sales data
    private List<SalesData> cachedSalesData = new ArrayList<>();

    /**
     * Caches the given sales data and writes it to a local file for offline access.
     *
     * @param salesDataList The list of SalesData objects to cache.
     */
    public void cacheSalesData(List<SalesData> salesDataList) {
        cachedSalesData.clear();
        cachedSalesData.addAll(salesDataList);

        // Save the cache to a file for offline use
        persistCacheToFile();
    }

    /**
     * Retrieves cached sales data.
     * If the cache is empty, attempts to load it from the local file.
     *
     * @return A list of cached SalesData objects.
     */
    public List<SalesData> getCachedSalesData() {
        if (cachedSalesData.isEmpty()) {
            loadCacheFromFile();
        }
        return new ArrayList<>(cachedSalesData);
    }

    /**
     * Extracts distinct years from the cached sales data.
     *
     * @return A list of unique years, sorted in ascending order.
     */
    public List<String> getDistinctYears() {
        return cachedSalesData.stream()
                .map(SalesData::getYear)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Extracts distinct regions from the cached sales data.
     *
     * @return A list of unique regions, sorted alphabetically.
     */
    public List<String> getDistinctRegions() {
        return cachedSalesData.stream()
                .map(SalesData::getRegion)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Extracts distinct vehicle models from the cached sales data.
     *
     * @return A list of unique vehicle models, sorted alphabetically.
     */
    public List<String> getDistinctModels() {
        return cachedSalesData.stream()
                .map(SalesData::getModel)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Filters cached sales data based on the provided year, region, and model.
     *
     * @param year   Year to filter by (null for no filtering).
     * @param region Region to filter by (null for no filtering).
     * @param model  Vehicle model to filter by (null for no filtering).
     * @return A filtered list of SalesData objects.
     */
    public List<SalesData> getFilteredSalesData(String year, String region, String model) {
        return cachedSalesData.stream()
                .filter(data -> (year == null || data.getYear().equals(year)) &&
                                (region == null || data.getRegion().equals(region)) &&
                                (model == null || data.getModel().equals(model)))
                .collect(Collectors.toList());
    }

    /**
     * Filters cached sales data within a specific range of years.
     *
     * @param startYear The starting year (inclusive).
     * @param endYear   The ending year (inclusive).
     * @return A filtered list of SalesData objects within the year range.
     */
    public List<SalesData> filterByYearRange(String startYear, String endYear) {
        return cachedSalesData.stream()
                .filter(data -> (startYear == null || data.getYear().compareTo(startYear) >= 0) &&
                                (endYear == null || data.getYear().compareTo(endYear) <= 0))
                .collect(Collectors.toList());
    }

    /**
     * Saves the cached sales data to a local file in JSON format.
     */
    private void persistCacheToFile() {
        try (Writer writer = new FileWriter(CACHE_FILE_PATH)) {
            Gson gson = new Gson();
            gson.toJson(cachedSalesData, writer);
        } catch (IOException e) {
            System.err.println("Error saving cache to file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Loads the cached sales data from a local file if it exists.
     */
    private void loadCacheFromFile() {
        try (Reader reader = new FileReader(CACHE_FILE_PATH)) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<SalesData>>() {}.getType();
            cachedSalesData = gson.fromJson(reader, listType);
        } catch (FileNotFoundException e) {
            System.out.println("Cache file not found. Starting with an empty cache.");
        } catch (IOException e) {
            System.err.println("Error reading cache from file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
