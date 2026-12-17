package dashboard;

/**
 * Config class to manage application-wide settings.
 * It handles the API endpoint URL and the offline mode status.
 */
public class Config {
    // Indicates whether the application is running in offline mode.
    private static boolean offlineMode = false;

    // Default API URL for fetching sales data.
    private static String apiUrl = "https://webteach.ljmu.ac.uk/DashService/SGetSales";

    /**
     * Returns the current offline mode status.
     *
     * @return true if offline mode is enabled, false otherwise.
     */
    public static boolean isOfflineMode() {
        return offlineMode;
    }

    /**
     * Updates the offline mode status.
     *
     * @param offline The new offline mode status (true or false).
     */
    public static void setOfflineMode(boolean offline) {
        offlineMode = offline;
    }

    /**
     * Retrieves the current API endpoint URL.
     *
     * @return The API URL as a String.
     */
    public static String getApiUrl() {
        return apiUrl;
    }

    /**
     * Updates the API endpoint URL.
     *
     * @param newApiUrl The new API URL to set.
     */
    public static void setApiUrl(String newApiUrl) {
        apiUrl = newApiUrl;
    }
}
