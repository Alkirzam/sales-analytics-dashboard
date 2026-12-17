package dashboard;

import com.google.gson.annotations.SerializedName;

/**
 * Represents a sales record, encapsulating details like year, region, model, quantity, quarter, and revenue.
 * This class is designed for use with JSON deserialization and CSV export.
 */
public class SalesData {

    // Fields mapped to JSON keys using Gson's @SerializedName annotation
    @SerializedName("Year")
    private String year; // Year of the sale

    @SerializedName("Region")
    private String region; // Region where the sale occurred

    @SerializedName("Vehicle")
    private String model; // Vehicle model sold

    @SerializedName("Quantity")
    private int quantity; // Quantity of vehicles sold

    @SerializedName("QTR")
    private int quarter; // Quarter of the year

    @SerializedName("Revenue")
    private double revenue; // Revenue generated from the sales

    /**
     * Constructor to initialize a SalesData object.
     *
     * @param year     The year of the sale.
     * @param region   The region where the sale occurred.
     * @param model    The vehicle model sold.
     * @param quantity The number of vehicles sold.
     * @param quarter  The quarter of the year (1 to 4).
     * @param revenue  The revenue generated from the sale.
     */
    public SalesData(String year, String region, String model, int quantity, int quarter, double revenue) {
        this.year = year;
        this.region = region;
        this.model = model;
        this.quantity = quantity;
        this.quarter = quarter;
        this.revenue = revenue;
    }

    // Getters and setters for encapsulation and data access

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getQuarter() {
        return quarter;
    }

    public void setQuarter(int quarter) {
        this.quarter = quarter;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    /**
     * Converts the SalesData object into a CSV-formatted string.
     *
     * @return A CSV row representation of this SalesData object.
     */
    public String toCSVRow() {
        return String.format("%s,%s,%s,%d,%d,%.2f", year, region, model, quantity, quarter, revenue);
    }

    /**
     * Overrides the toString() method to provide a readable representation of the SalesData object.
     *
     * @return A string representing the contents of this SalesData object.
     */
    @Override
    public String toString() {
        return "SalesData{" +
                "year='" + year + '\'' +
                ", region='" + region + '\'' +
                ", model='" + model + '\'' +
                ", quantity=" + quantity +
                ", quarter=" + quarter +
                ", revenue=" + revenue +
                '}';
    }
}
