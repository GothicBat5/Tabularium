package systeminteg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DataModel
{
    public enum ColumnKind
    {
        NUMBER,
        TEXT
    }

    private final ObservableList<String> columns = FXCollections.observableArrayList();
    private final ObservableList<ObservableList<String>> rows = FXCollections.observableArrayList();

    private final List<Runnable> structureListeners = new ArrayList<>();
    private final List<Runnable> dataListeners = new ArrayList<>();

    public ObservableList<String> getColumns()
    {
        return columns;
    }

    public ObservableList<ObservableList<String>> getRows()
    {
        return rows;
    }

    public void addStructureListener(Runnable listener)
    {
        structureListeners.add(listener);
    }

    public void addDataListener(Runnable listener)
    {
        dataListeners.add(listener);
    }

    public void newSheet(String... columnNames)
    {
        rows.clear();
        columns.setAll(columnNames);
        fireStructure();
    }

    public void loadData(List<String> columnNames, List<List<String>> data)
    {
        List<String> names = new ArrayList<>();

        for (int i = 0; i < columnNames.size(); i++)
        {
            String name = columnNames.get(i).trim();
            names.add(name.isEmpty() ? "Column " + (i + 1) : name);
        }

        columns.setAll(names);

        List<ObservableList<String>> loaded = new ArrayList<>();

        for (List<String> values : data)
        {
            loaded.add(createRow(values.toArray(new String[0])));
        }

        rows.setAll(loaded);
        fireStructure();
    }

    public void addColumn(String name)
    {
        columns.add(name);

        for (ObservableList<String> row : rows)
        {
            row.add("");
        }

        fireStructure();
    }

    public void removeColumn(int index)
    {
        if (columns.size() <= 1 || !isValidColumn(index))
        {
            return;
        }

        columns.remove(index);

        for (ObservableList<String> row : rows)
        {
            row.remove(index);
        }

        fireStructure();
    }

    public void renameColumn(int index, String name)
    {
        if (!isValidColumn(index))
        {
            return;
        }

        columns.set(index, name);
        fireStructure();
    }

    public void addRow(String... values)
    {
        rows.add(createRow(values));
        fireData();
    }

    public void removeRow(int index)
    {
        if (!isValidRow(index))
        {
            return;
        }

        rows.remove(index);
        fireData();
    }

    public void setCell(int row, int column, String value)
    {
        if (!isValidRow(row) || !isValidColumn(column))
        {
            return;
        }

        rows.get(row).set(column, value == null ? "" : value);
        fireData();
    }

    public ColumnKind getColumnKind(int column)
    {
        int filled = 0;
        int numbers = 0;

        for (ObservableList<String> row : rows)
        {
            String text = row.get(column).trim();

            if (text.isEmpty())
            {
                continue;
            }

            filled++;

            if (toNumber(text) != null)
            {
                numbers++;
            }
        }

        boolean mostlyNumbers = filled > 0 && numbers * 2 >= filled;

        return mostlyNumbers ? ColumnKind.NUMBER : ColumnKind.TEXT;
    }

    public int countNonNumbers(int column)
    {
        int count = 0;

        for (ObservableList<String> row : rows)
        {
            String text = row.get(column).trim();

            if (!text.isEmpty() && toNumber(text) == null)
            {
                count++;
            }
        }

        return count;
    }

    public double getTotal(int valueColumn)
    {
        double total = 0;

        for (ObservableList<String> row : rows)
        {
            total += parseNumber(row.get(valueColumn));
        }

        return total;
    }

    public Map<String, Double> getValuesByLabel(int valueColumn)
    {
        Map<String, Double> values = new LinkedHashMap<>();

        for (int i = 0; i < rows.size(); i++)
        {
            ObservableList<String> row = rows.get(i);

            String label = row.get(0).trim();

            if (label.isEmpty())
            {
                label = "Row " + (i + 1);
            }

            String unique = label;
            int suffix = 1;

            while (values.containsKey(unique))
            {
                suffix++;
                unique = label + " (" + suffix + ")";
            }

            values.put(unique, parseNumber(row.get(valueColumn)));
        }

        return values;
    }

    public Map<String, Double> getCounts(int column)
    {
        Map<String, Double> counts = new LinkedHashMap<>();
        Map<String, String> displayNames = new HashMap<>();

        for (ObservableList<String> row : rows)
        {
            String text = row.get(column).trim();

            if (text.isEmpty())
            {
                continue;
            }

            String name = displayNames.computeIfAbsent(text.toLowerCase(), key -> text);
            counts.merge(name, 1.0, Double::sum);
        }

        return counts;
    }

    private ObservableList<String> createRow(String[] values)
    {
        ObservableList<String> row = FXCollections.observableArrayList();

        for (int i = 0; i < columns.size(); i++)
        {
            boolean hasValue = i < values.length && values[i] != null;
            row.add(hasValue ? values[i] : "");
        }

        return row;
    }

    private boolean isValidRow(int index)
    {
        return index >= 0 && index < rows.size();
    }

    private boolean isValidColumn(int index)
    {
        return index >= 0 && index < columns.size();
    }

    private Double toNumber(String text)
    {
        String cleaned = text.trim().replace(",", "");

        try {
            double value = Double.parseDouble(cleaned);
            return Double.isFinite(value) ? value : null;
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private double parseNumber(String text)
    {
        Double value = toNumber(text);
        return value == null ? 0 : value;
    }

    private void fireStructure()
    {
        for (Runnable listener : structureListeners)
        {
            listener.run();
        }

        fireData();
    }

    private void fireData()
    {
        for (Runnable listener : dataListeners)
        {
            listener.run();
        }
    }
}