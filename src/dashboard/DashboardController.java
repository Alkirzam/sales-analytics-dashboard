package dashboard;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles user interactions, chart updates, and filtering in the Sales Dashboard.
 */
public class DashboardController {

    // FXML UI components
    @FXML private TextField apiEndpointField;
    @FXML private ComboBox<String> regionComboBox, modelComboBox;
    @FXML private Slider yearStartSlider, yearEndSlider;
    @FXML private Label yearRangeLabel, statusLabel;
    @FXML private Button setApiEndpointButton, resetButton, exportCSVButton;
    @FXML private PieChart pieChart;
    @FXML private StackedBarChart<String, Number> stackedBarChart;
    @FXML private TableView<SalesData> dataTable;
    @FXML private TableColumn<SalesData, String> yearColumn, regionColumn, modelColumn;
    @FXML private TableColumn<SalesData, Integer> quantityColumn, quarterColumn;
    @FXML private TableColumn<SalesData, Double> revenueColumn;

    // Backend services
    private SalesService salesService;
    private List<SalesData> allSalesData;

    @FXML
    public void initialize() {
        // Initialize services and UI components
        salesService = new SalesService();
        initializeTableView();
        initializeSliders();
        initializeButtons();

        // Load data and display charts
        allSalesData = salesService.getSalesData(statusLabel);
        populateFilters();
        updateCharts(allSalesData);
    }

    /** Configures the TableView with appropriate columns. */
    private void initializeTableView() {
        yearColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getYear()));
        regionColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRegion()));
        modelColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModel()));
        quantityColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantity()).asObject());
        quarterColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuarter()).asObject());
        revenueColumn.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getRevenue()).asObject());
    }

    /** Adds listeners to the year range sliders. */
    private void initializeSliders() {
        yearStartSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateYearRange());
        yearEndSlider.valueProperty().addListener((obs, oldVal, newVal) -> updateYearRange());
    }

    /** Configures buttons for specific actions. */
    private void initializeButtons() {
        setApiEndpointButton.setOnAction(event -> updateApiEndpoint());
        resetButton.setOnAction(event -> resetFilters());
        exportCSVButton.setOnAction(event -> exportDataToCSV());
    }

    /** Populates the ComboBoxes with filter options. */
    private void populateFilters() {
        populateComboBox(regionComboBox, "All", allSalesData.stream().map(SalesData::getRegion).distinct().sorted().collect(Collectors.toList()));
        populateComboBox(modelComboBox, "All", allSalesData.stream().map(SalesData::getModel).distinct().sorted().collect(Collectors.toList()));
    }

    /** Populates a ComboBox with items and sets its behavior. */
    private void populateComboBox(ComboBox<String> comboBox, String defaultOption, List<String> items) {
        comboBox.getItems().clear();
        comboBox.getItems().add(defaultOption);
        comboBox.getItems().addAll(items);
        comboBox.setValue(defaultOption);
        comboBox.setOnAction(event -> updateCharts(filterData()));
    }

    /** Resets all filters to their default values. */
    private void resetFilters() {
        regionComboBox.setValue("All");
        modelComboBox.setValue("All");
        yearStartSlider.setValue(2000);
        yearEndSlider.setValue(2025);
        updateCharts(allSalesData);
    }

    /** Updates the year range label and filters data. */
    private void updateYearRange() {
        int startYear = (int) yearStartSlider.getValue();
        int endYear = (int) yearEndSlider.getValue();
        yearRangeLabel.setText(String.format("Year Range: %d - %d", startYear, endYear));
        updateCharts(filterData());
    }

    /** Updates charts and table with filtered data. */
    private void updateCharts(List<SalesData> filteredData) {
        updatePieChart(filteredData);
        updateStackedBarChart(filteredData);
        updateTable(filteredData);
    }

    /** Updates the PieChart with region-based sales data. */
    private void updatePieChart(List<SalesData> filteredData) {
        pieChart.getData().clear();
        Map<String, Integer> dataByRegion = filteredData.stream()
                .collect(Collectors.groupingBy(SalesData::getRegion, Collectors.summingInt(SalesData::getQuantity)));

        dataByRegion.forEach((region, quantity) -> {
            PieChart.Data slice = new PieChart.Data(region, quantity);
            pieChart.getData().add(slice);
            Platform.runLater(() -> slice.getNode().setOnMouseClicked(e -> {
                regionComboBox.setValue(region);
                updateCharts(filterData());
            }));
        });
    }

    /** Updates the StackedBarChart with year-region sales data. */
    private void updateStackedBarChart(List<SalesData> filteredData) {
        stackedBarChart.getData().clear();

        Map<String, Map<String, Integer>> dataByYearAndRegion = filteredData.stream()
                .collect(Collectors.groupingBy(SalesData::getYear,
                        Collectors.groupingBy(SalesData::getRegion, Collectors.summingInt(SalesData::getQuantity))));

        dataByYearAndRegion.forEach((year, regionMap) -> {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(year);

            regionMap.forEach((region, quantity) -> {
                XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(region, quantity);
                series.getData().add(dataPoint);
                Platform.runLater(() -> dataPoint.getNode().setOnMouseClicked(e -> {
                    yearStartSlider.setValue(Double.parseDouble(year));
                    yearEndSlider.setValue(Double.parseDouble(year));
                    regionComboBox.setValue(region);
                    updateCharts(filterData());
                }));
            });

            stackedBarChart.getData().add(series);
        });
    }

    /** Updates the TableView with filtered data. */
    private void updateTable(List<SalesData> filteredData) {
        dataTable.getItems().setAll(filteredData);
    }

    /** Filters data based on selected criteria. */
    private List<SalesData> filterData() {
        int startYear = (int) yearStartSlider.getValue();
        int endYear = (int) yearEndSlider.getValue();
        String region = "All".equals(regionComboBox.getValue()) ? null : regionComboBox.getValue();
        String model = "All".equals(modelComboBox.getValue()) ? null : modelComboBox.getValue();

        return salesService.filterSalesDataByYearRangeAndAttributes(
                String.valueOf(startYear), String.valueOf(endYear), region, model);
    }

    /** Updates the API endpoint and reloads data. */
    private void updateApiEndpoint() {
        salesService.setApiEndpoint(apiEndpointField.getText());
        allSalesData = salesService.getSalesData(statusLabel);
        resetFilters();
        populateFilters();
    }

    /** Exports the current data to a CSV file. */
    private void exportDataToCSV() {
        try {
            salesService.exportToCsv(dataTable.getItems(), "filtered_sales_data.csv");
            statusLabel.setText("Data exported successfully.");
        } catch (Exception e) {
            statusLabel.setText("Export failed: " + e.getMessage());
        }
    }
}
