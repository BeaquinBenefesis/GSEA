package io.output;

import model.EnrichmentResults;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class EnrichmentWriter {
    public static void writeEnrichmentResults(EnrichmentResults results, Path path) {
        StringBuilder sb = new StringBuilder();
        sb.append("term").append('\t').append("name").append('\t').append("size").append('\t').append("is_true").append('\t').append("noverlap").append('\t').append("hg_pval").append('\t').append("hg_fdr").append('\t').append("fej_pval").append('\t').append("fej_fdr").append('\t').append("ks_stat").append('\t').append("ks_pval").append('\t').append("ks_fdr").append('\t').append("shortest_path_to_a_true").append('\n');
        try (BufferedWriter writer = new BufferedWriter((Files.newBufferedWriter(path, StandardOpenOption.CREATE)), 512 * 1024)) {
            writer.write(sb.toString());
            for (int i = 0; i < results.resultsSize; i++) {
                writer.write(results.getResultsRow(i));
                writer.write('\n');
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
