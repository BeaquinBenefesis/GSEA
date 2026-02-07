package io.output;

import model.EnrichmentResults;
import model.OverlapRecord;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class OverlapWriter {
    public static void writeOverlapResults(List<OverlapRecord> records, Path path) {
        StringBuilder sb = new StringBuilder();
        sb.append("term1").append('\t').append("term2").append('\t').append("is_relative").append('\t').append("path_length").append('\t').append("num_overlapping").append('\t').append("max_ov_percent").append('\n');
        try (BufferedWriter writer = new BufferedWriter((Files.newBufferedWriter(path, StandardOpenOption.CREATE)), 512 * 1024)) {
            writer.write(sb.toString());
            for (OverlapRecord record : records) {
                writer.write(record.toString());
                writer.write('\n');
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
