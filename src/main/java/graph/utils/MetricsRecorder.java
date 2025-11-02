
package graph.utils;

import com.opencsv.CSVWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MetricsRecorder {
    private final String filePath;
    private final List<String[]> records = new ArrayList<>();

    public MetricsRecorder(String filePath) {
        this.filePath = filePath;
        File file = new File(filePath);
        if (!file.exists()) {
            records.add(new String[]{"Timestamp", "Dataset", "Algorithm", "Nodes", "Edges", "Operations", "Time(ns)"});
        }
    }

    public void record(String algorithm, Metrics metrics, String dataset, int n, int m) {
        records.add(new String[]{
                LocalDateTime.now().toString(),
                dataset,
                algorithm,
                String.valueOf(n),
                String.valueOf(m),
                String.valueOf(metrics.getOps()),
                String.valueOf(metrics.getTime())
        });
    }

    public void save() {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath, true))) {
            writer.writeAll(records);
        } catch (IOException e) {
            System.err.println("Error saving metrics: " + e.getMessage());
        }
    }
}

