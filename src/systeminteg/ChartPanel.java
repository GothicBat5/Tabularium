package systeminteg;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.StackPane;

public class ChartPanel extends StackPane
{
    public enum Type
    {
        BAR("Bar"),
        HORIZONTAL("Horizontal Bar"),
        LINE("Line"),
        AREA("Area"),
        SCATTER("Scatter");

        private final String label;

        Type(String label)
        {
            this.label = label;
        }

        @Override
        public String toString()
        {
            return label;
        }
    }

    private Type type = Type.BAR;
    private Map<String, Double> totals = new LinkedHashMap<>();
    private String xLabel = "";
    private String yLabel = "";

    public ChartPanel()
    {
        setPrefHeight(320);
        render();
    }

    public void setType(Type type)
    {
        this.type = type;
        render();
    }

    public void update(Map<String, Double> totals, String xLabel, String yLabel)
    {
        this.totals = new LinkedHashMap<>(totals);
        this.xLabel = xLabel == null ? "" : xLabel;
        this.yLabel = yLabel == null ? "" : yLabel;
        render();
    }

    private void render()
    {
        Chart chart = type == Type.HORIZONTAL ? createHorizontalChart() : createVerticalChart();

        chart.setTitle(buildTitle());
        chart.setLegendVisible(false);
        chart.setAnimated(false);

        getChildren().setAll(chart);
    }

    private String buildTitle()
    {
        if (xLabel.isEmpty() || yLabel.isEmpty())
        {
            return "Data Overview";
        }

        return yLabel + " by " + xLabel;
    }

    private XYChart<String, Number> createVerticalChart()
    {
        XYChart<String, Number> chart = newVerticalChart(createCategoryAxis(), createValueAxis());
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        for (Map.Entry<String, Double> entry : totals.entrySet())
        {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        chart.getData().add(series);

        return chart;
    }

    private XYChart<String, Number> newVerticalChart(CategoryAxis xAxis, NumberAxis yAxis)
    {
        switch (type)
        {
            case LINE: return new LineChart<>(xAxis, yAxis);

            case AREA: return new AreaChart<>(xAxis, yAxis);

            case SCATTER: return new ScatterChart<>(xAxis, yAxis);

            default: return new BarChart<>(xAxis, yAxis);
        }
    }

    private BarChart<Number, String> createHorizontalChart()
    {
        BarChart<Number, String> chart = new BarChart<>(createValueAxis(), createCategoryAxis());
        XYChart.Series<Number, String> series = new XYChart.Series<>();

        for (Map.Entry<String, Double> entry : totals.entrySet())
        {
            series.getData().add(new XYChart.Data<>(entry.getValue(), entry.getKey()));
        }

        chart.getData().add(series);

        return chart;
    }

    private CategoryAxis createCategoryAxis()
    {
        CategoryAxis axis = new CategoryAxis();

        axis.setAutoRanging(false);
        axis.setCategories(FXCollections.observableArrayList(totals.keySet()));
        axis.setLabel(xLabel);

        return axis;
    }

    private NumberAxis createValueAxis()
    {
        NumberAxis axis = new NumberAxis();
        axis.setLabel(yLabel);

        if (isSmallWholeData())
        {
            double max = 0;

            for (double value : totals.values())
            {
                max = Math.max(max, value);
            }

            axis.setAutoRanging(false);
            axis.setLowerBound(0);
            axis.setUpperBound(max + 1);
            axis.setTickUnit(1);
        }

        return axis;
    }

    private boolean isSmallWholeData()
    {
        for (double value : totals.values())
        {
            if (value < 0 || value > 10 || value != Math.floor(value))
            {
                return false;
            }
        }

        return true;
    }
}