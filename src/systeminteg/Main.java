package systeminteg;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application
{
    private enum ViewMode
    {
        AUTO("Auto"),
        NUMBERS("Numbers"),
        COUNTS("Counts");

        private final String label;

        ViewMode(String label)
        {
            this.label = label;
        }

        @Override
        public String toString()
        {
            return label;
        }
    }

    private static final int DEFAULT_VALUE_COLUMN = 2;

    private final DataModel model = new DataModel();

    private final ChartPanel chartPanel = new ChartPanel();
    private final PieChart pieChart = new PieChart();
    private final Label totalLabel = new Label();
    private final Label hintLabel = new Label();
    private final Label statusLabel = new Label();

    private final ComboBox<ChartPanel.Type> typeBox = new ComboBox<>();
    private final ComboBox<String> valueBox = new ComboBox<>();
    private final ComboBox<ViewMode> modeBox = new ComboBox<>();

    private final PauseTransition autosaveTimer = new PauseTransition(Duration.millis(600));

    private Stage window;
    private boolean updatingBox = false;

    @Override
    public void start(Stage stage)
    {
        window = stage;

        if (!loadAutosave())
        {
            loadSampleData();
        }

        pieChart.setAnimated(false);
        pieChart.setPrefHeight(300);

        totalLabel.setStyle("-fx-font-size: 22px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #2563eb;");

        hintLabel.setStyle("-fx-text-fill: #6b7280;");
        statusLabel.setStyle("-fx-text-fill: #6b7280;");

        typeBox.getItems().setAll(ChartPanel.Type.values());
        typeBox.getSelectionModel().select(ChartPanel.Type.BAR);
        typeBox.setOnAction(e -> changeChartType());

        modeBox.getItems().setAll(ViewMode.values());
        modeBox.getSelectionModel().select(ViewMode.AUTO);
        modeBox.setOnAction(e -> refreshCharts());

        valueBox.setOnAction(e -> refreshCharts());

        Button newButton = new Button("New");
        newButton.setOnAction(e -> createNewSheet());

        Button openButton = new Button("Open");
        openButton.setOnAction(e -> openFromFile());

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> saveToFile());

        HBox fileBar = new HBox(10, newButton, openButton, saveButton, createSpacer(), new Label("Chart:"), typeBox);

        fileBar.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2, totalLabel, hintLabel);

        HBox valueBar = new HBox(10, titleBox, createSpacer(), new Label("Value:"), valueBox, new Label("As:"), modeBox);

        valueBar.setAlignment(Pos.CENTER_LEFT);

        EditorPanel editor = new EditorPanel(model);
        VBox.setVgrow(editor, Priority.ALWAYS);

        VBox leftPanel = new VBox(12, fileBar, valueBar, chartPanel, editor, statusLabel);
        VBox rightPanel = new VBox(15, pieChart);

        leftPanel.setPrefWidth(650);
        rightPanel.setPrefWidth(350);

        HBox dashboard = new HBox(20, leftPanel, rightPanel);

        dashboard.setPadding(new Insets(20));
        dashboard.setAlignment(Pos.TOP_CENTER);
        dashboard.setStyle("-fx-background-color: #f4f6f9;");

        refreshValueBox();
        model.addStructureListener(this::refreshValueBox);
        model.addDataListener(this::refreshCharts);

        autosaveTimer.setOnFinished(e -> autosave());
        model.addDataListener(autosaveTimer::playFromStart);

        stage.setOnCloseRequest(e -> autosave());

        Scene scene = new Scene(dashboard, 1050, 820);

        stage.setTitle("VisualData");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.show();
    }

    private Region createSpacer()
    {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        return spacer;
    }

    private void loadSampleData()
    {
        String[] products = {
            "Laptop", "Mouse", "Keyboard",
            "Monitor", "Headset", "Webcam"
        };

        String[] categories = {
            "Electronics", "Accessories", "Accessories",
            "Electronics", "Accessories", "Electronics"
        };

        int[] quantities = {15, 40, 25, 12, 30, 18};

        model.addColumn("Product");
        model.addColumn("Category");
        model.addColumn("Quantity");

        for (int i = 0; i < products.length; i++)
        {
            model.addRow(products[i], categories[i], String.valueOf(quantities[i]));
        }
    }

    private boolean loadAutosave()
    {
        Path path = CsvStorage.getAutosavePath();

        if (!Files.exists(path))
        {
            return false;
        }

        try {
            CsvStorage.load(model, path);
            return true;
        }
        catch (IOException e)
        {
            return false;
        }
    }

    private void autosave()
    {
        try {
            CsvStorage.save(model, CsvStorage.getAutosavePath());
            showStatus("Autosaved at " + currentTime());
        }
        catch (IOException e)
        {
            showStatus("Autosave failed: " + e.getMessage());
        }
    }

    private void saveToFile()
    {
        FileChooser chooser = createFileChooser("Save Sheet");
        chooser.setInitialFileName("sheet.csv");

        File file = chooser.showSaveDialog(window);

        if (file == null)
        {
            return;
        }

        if (!file.getName().toLowerCase().endsWith(".csv"))
        {
            file = new File(file.getPath() + ".csv");
        }

        try {
            CsvStorage.save(model, file.toPath());
            showStatus("Saved to " + file.getName());
        }
        catch (IOException e)
        {
            showError("Could not save the file.", e.getMessage());
        }
    }

    private void openFromFile()
    {
        if (!confirmDiscard("Replace the current data with the opened file?"))
        {
            return;
        }

        File file = createFileChooser("Open Sheet").showOpenDialog(window);

        if (file == null)
        {
            return;
        }

        try {
            CsvStorage.load(model, file.toPath());
            showStatus("Opened " + file.getName());
        }
        catch (IOException e)
        {
            showError("Could not open the file.", e.getMessage());
        }
    }

    private FileChooser createFileChooser(String title)
    {
        FileChooser chooser = new FileChooser();

        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));

        return chooser;
    }

    private void createNewSheet()
    {
        if (!confirmDiscard("Discard the current data and start a blank sheet?"))
        {
            return;
        }

        updatingBox = true;
        valueBox.getSelectionModel().clearSelection();
        updatingBox = false;

        model.newSheet("Name", "Category", "Quantity");
        model.addRow();
    }

    private boolean confirmDiscard(String message)
    {
        if (model.getRows().isEmpty())
        {
            return true;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);

        alert.setTitle("Please Confirm");
        alert.setHeaderText(null);

        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private void showError(String title, String message)
    {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);

        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    private void showStatus(String text)
    {
        statusLabel.setText(text);
    }

    private String currentTime()
    {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    private void changeChartType()
    {
        ChartPanel.Type type = typeBox.getValue();

        if (type != null)
        {
            chartPanel.setType(type);
        }
    }

    private void refreshValueBox()
    {
        updatingBox = true;

        int previous = valueBox.getSelectionModel().getSelectedIndex();
        int size = model.getColumns().size();

        valueBox.getItems().setAll(model.getColumns());

        if (previous >= 0 && previous < size)
        {
            valueBox.getSelectionModel().select(previous);
        }
        else {
            valueBox.getSelectionModel().select(Math.min(DEFAULT_VALUE_COLUMN, size - 1));
        }

        updatingBox = false;
    }

    private void refreshCharts()
    {
        if (updatingBox)
        {
            return;
        }

        int column = valueBox.getSelectionModel().getSelectedIndex();

        if (column < 0)
        {
            return;
        }

        if (showAsNumbers(column))
        {
            showNumbers(column);
        }
        else {
            showCounts(column);
        }
    }

    private boolean showAsNumbers(int column)
    {
        switch (modeBox.getValue())
        {
            case NUMBERS: return true;

            case COUNTS: return false;

            default: return model.getColumnKind(column) == DataModel.ColumnKind.NUMBER;
        }
    }

    private void showNumbers(int column)
    {
        String name = valueBox.getValue();
        Map<String, Double> values = model.getValuesByLabel(column);
        int skipped = model.countNonNumbers(column);

        chartPanel.update(values, model.getColumns().get(0), name);
        updatePieChart(values, name);

        totalLabel.setText("Total " + name + ": " + format(model.getTotal(column)));

        String hint = "One value per row";

        if (skipped > 0)
        {
            String cells = skipped == 1 ? "1 cell isn't a number" : skipped + " cells aren't numbers";
            hint += " · " + cells + ", counted as 0";
        }

        hintLabel.setText(hint);
    }

    private void showCounts(int column)
    {
        String name = valueBox.getValue();
        Map<String, Double> counts = model.getCounts(column);

        int filled = 0;

        for (double count : counts.values())
        {
            filled += (int) count;
        }

        chartPanel.update(counts, name, "Count");
        updatePieChart(counts, name);

        totalLabel.setText(name + ": " + pluralize(counts.size(), "unique value"));

        String prefix = modeBox.getValue() == ViewMode.AUTO ? "Text column · " : "";
        String filledText = pluralize(filled, "filled cell");

        hintLabel.setText(prefix + "counting how often each value appears (" + filledText + ")");
    }

    private void updatePieChart(Map<String, Double> values, String name)
    {
        pieChart.setTitle("Share of " + name);
        pieChart.getData().clear();

        for (Map.Entry<String, Double> entry : values.entrySet())
        {
            if (entry.getValue() > 0)
            {
                pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
        }
    }

    private String pluralize(int count, String word)
    {
        return count + " " + word + (count == 1 ? "" : "s");
    }

    private String format(double value)
    {
        if (value == Math.floor(value))
        {
            return String.valueOf((long) value);
        }

        return String.format("%.2f", value);
    }

    public static void main(String[] args)
    {
        launch(args);
    }
}