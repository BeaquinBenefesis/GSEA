package io.mapping;

import model.GoToGeneMapping;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class EnsemblMappingLoader implements MappingLoader{
    @Override
    public GoToGeneMapping load(Path path) {
        GoToGeneMapping mapping = new GoToGeneMapping();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line = reader.readLine(); // skip header

            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) continue;

                String[] cols = line.split("\t", -1);
                if (cols.length < 3) continue;

                String hgnc = cols[1].trim(); // gene id we use in this assignment
                String gos = cols[2].trim();  // GO list separated by '—'

                if (hgnc.isEmpty() || gos.isEmpty()) continue;

                String[] goIds;
                if (gos.indexOf('|') >= 0) {
                    goIds = gos.split("\\|", -1);
                } else {
                    goIds = new String[] { gos };
                }

                for (String goId : goIds) {
                    mapping.add(goId, hgnc);
                }

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return mapping;
    }
}
