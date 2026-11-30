package systeminteg;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage
{
    public static Path getAutosavePath()
    {
        return Paths.get(System.getProperty("user.home"), ".visualdata", "autosave.csv");
    }

    public static void save(DataModel model, Path path) throws IOException
    {
        boolean singleColumn = model.getColumns().size() == 1;
        StringBuilder out = new StringBuilder();

        appendRecord(out, model.getColumns(), singleColumn);

        for (List<String> row : model.getRows())
        {
            appendRecord(out, row, singleColumn);
        }

        writeFile(path, out.toString());
    }

    public static void load(DataModel model, Path path) throws IOException
    {
        String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        List<List<String>> records = parse(text);

        if (records.isEmpty())
        {
            throw new IOException("The file is empty.");
        }

        List<String> header = records.get(0);
        List<List<String>> data = records.subList(1, records.size());

        model.loadData(header, data);
    }

    private static void writeFile(Path path, String content) throws IOException
    {
        Path parent = path.toAbsolutePath().getParent();

        if (parent != null)
        {
            Files.createDirectories(parent);
        }

        Path temp = path.resolveSibling(path.getFileName() + ".tmp");

        Files.write(temp, content.getBytes(StandardCharsets.UTF_8));
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void appendRecord(StringBuilder out, List<String> values, boolean singleColumn)
    {
        for (int i = 0; i < values.size(); i++)
        {
            if (i > 0)
            {
                out.append(',');
            }

            out.append(escape(values.get(i), singleColumn));
        }

        out.append('\n');
    }

    private static String escape(String value, boolean singleColumn)
    {
        boolean needsQuotes = value.contains(",") || value.contains("\"")
            || value.contains("\n")
            || value.contains("\r") || (singleColumn && value.isEmpty());

        if (!needsQuotes)
        {
            return value;
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<List<String>> parse(String text)
    {
        List<List<String>> records = new ArrayList<>();
        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean inQuotes = false;
        boolean hasContent = false;

        if (text.startsWith("\uFEFF"))
        {
            text = text.substring(1);
        }

        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);

            if (inQuotes)
            {
                if (c != '"')
                {
                    field.append(c);
                }
                else if (i + 1 < text.length() && text.charAt(i + 1) == '"')
                {
                    field.append('"');
                    i++;
                }
                else
                {
                    inQuotes = false;
                }
            }
            else if (c == '"')
            {
                inQuotes = true;
                hasContent = true;
            }
            else if (c == ',')
            {
                record.add(field.toString());
                field.setLength(0);
                hasContent = true;
            }
            else if (c == '\n' || c == '\r')
            {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n')
                {
                    i++;
                }

                if (hasContent)
                {
                    record.add(field.toString());
                    records.add(record);
                }

                record = new ArrayList<>();
                field.setLength(0);
                hasContent = false;
            }
            else
            {
                field.append(c);
                hasContent = true;
            }
        }

        if (hasContent)
        {
            record.add(field.toString());
            records.add(record);
        }

        return records;
    }
}