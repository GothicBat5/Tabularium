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
    private final DataModel model = new DataModel();

    private final ChartPanel chartPanel = new ChartPanel();
    private final PieChart pieChart = new PieChart();
    private final Label totalLabel = new Label();
    private final Label statusLabel = new Label();

    private final ComboBox<ChartPanel.Type> typeBox = new ComboBox<>();
    private final ComboBox<String> labelBox = new ComboBox<>();
    private final ComboBox<String> valueBox = new ComboBox<>();
    private final ComboBox<String> groupBox = new ComboBox<>();

    private final PauseTransition autosaveTimer = new PauseTransition(Duration.millis(600));

    private Stage window;
    private boolean updatingBoxes = false;

    @Override
    public void start(Stage stage)
    {
        window = stage;

        if (!loadAutosave())
        {
            loadSampleData();
        }

        pieChart.setTitle("Distribution");
        pieChart.setAnimated(false);
        pieChart.setPrefHeight(300);

        totalLabel.setStyle("-fx-font-size: 22px;" + "-fx-font-weight: bold;" + "-fx-text-fill: #2563eb;");

        statusLabel.setStyle("-fx-text-fill: #6b7280;");

        typeBox.getItems().setAll(ChartPanel.Type.values());
        typeBox.getSelectionModel().select(ChartPanel.Type.BAR);
        typeBox.setOnAction(e -> changeChartType());

        Button newButton = new Button("New");
        newButton.setOnAction(e -> createNewSheet());

        Button openButton = new Button("Open");
        openButton.setOnAction(e -> openFromFile());

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> saveToFile());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox fileBar = new HBox(10, newButton, openButton, saveButton, spacer, new Label("Chart:"), typeBox);

        fileBar.setAlignment(Pos.CENTER_LEFT);

        HBox controls = new HBox(10, new Label("Label:"), labelBox,
            new Label("Value:"), valueBox,
            new Label("Group:"), groupBox);

        controls.setAlignment(Pos.CENTER_LEFT);

        labelBox.setOnAction(e -> refreshCharts());
        valueBox.setOnAction(e -> refreshCharts());
        groupBox.setOnAction(e -> refreshCharts());

        EditorPanel editor = new EditorPanel(model);
        VBox.setVgrow(editor, Priority.ALWAYS);

        VBox leftPanel = new VBox(12, fileBar, totalLabel, controls, chartPanel, editor, statusLabel);
        VBox rightPanel = new VBox(15, pieChart);

        leftPanel.setPrefWidth(650);
        rightPanel.setPrefWidth(350);

        HBox dashboard = new HBox(20, leftPanel, rightPanel);

        dashboard.setPadding(new Insets(20));
        dashboard.setAlignment(Pos.TOP_CENTER);
        dashboard.setStyle("-fx-background-color: #f4f6f9;");

        refreshBoxes();
        model.addStructureListener(this::refreshBoxes);
        model.addDataListener(this::refreshCharts);

        autosaveTimer.setOnFinished(e -> autosave());
        model.addDataListener(autosaveTimer::playFromStart);

        stage.setOnCloseRequest(e -> autosave());

        Scene scene = new Scene(dashboard, 1050, 820);

        stage.setTitle("VisualData");
        stage.setScene(scene);
        stage.show();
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

        clearBoxSelections();
        model.newSheet("Name", "Category", "Quantity");
        model.addRow();
    }

    private boolean confirmDiscard(String message)
    {
        if (model.getRows().isEmpty())
        {
            return true;
        }

        Alert alert = new Alert(
            Alert.AlertType.CONFIRMATION,
            message,
            ButtonType.OK,
            ButtonType.CANCEL);

        alert.setTitle("Please Confirm");
        alert.setHeaderText(null);

        return alert.showAndWait()
            .filter(button -> button == ButtonType.OK)
            .isPresent();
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

    private void clearBoxSelections()
    {
        updatingBoxes = true;

        labelBox.getSelectionModel().clearSelection();
        valueBox.getSelectionModel().clearSelection();
        groupBox.getSelectionModel().clearSelection();

        updatingBoxes = false;
    }

    private void refreshBoxes()
    {
        updatingBoxes = true;

        fillBox(labelBox, 0);
        fillBox(valueBox, 2);
        fillBox(groupBox, 1);

        updatingBoxes = false;
    }

    private void fillBox(ComboBox<String> box, int defaultIndex)
    {
        int previous = box.getSelectionModel().getSelectedIndex();
        int size = model.getColumns().size();

        box.getItems().setAll(model.getColumns());

        if (previous >= 0 && previous < size)
        {
            box.getSelectionModel().select(previous);
        }
        else
        {
            box.getSelectionModel().select(Math.min(defaultIndex, size - 1));
        }
    }

    private void refreshCharts()
    {
        if (updatingBoxes)
        {
            return;
        }

        int labelCol = labelBox.getSelectionModel().getSelectedIndex();
        int valueCol = valueBox.getSelectionModel().getSelectedIndex();
        int groupCol = groupBox.getSelectionModel().getSelectedIndex();

        if (labelCol < 0 || valueCol < 0 || groupCol < 0)
        {
            return;
        }

        Map<String, Double> barTotals = model.getGroupTotals(labelCol, valueCol);
        Map<String, Double> pieTotals = model.getGroupTotals(groupCol, valueCol);
        double total = model.getTotal(valueCol);

        chartPanel.update(barTotals, labelBox.getValue(), valueBox.getValue());
        updatePieChart(pieTotals);

        totalLabel.setText("Total " + valueBox.getValue() + ": " + format(total));
    }

    private void updatePieChart(Map<String, Double> totals)
    {
        pieChart.getData().clear();

        for (Map.Entry<String, Double> entry : totals.entrySet())
        {
            if (entry.getValue() > 0)
            {
                pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
        }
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