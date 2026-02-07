package io.mapping;

import model.GoToGeneMapping;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;

public class GafMappingLoader implements MappingLoader{
    @Override
    public GoToGeneMapping load(Path path) {
        try (
                InputStream fileIn = Files.newInputStream(path);
                GZIPInputStream gzipIn = new GZIPInputStream(fileIn);
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(gzipIn, StandardCharsets.UTF_8))
        ) {
            GoToGeneMapping mapping = new GoToGeneMapping();
            String line;
            while ((line = reader.readLine()) != null) {

                // Skip comments
                if (line.isEmpty() || line.charAt(0) == '!') {
                    continue;
                }

                // GAF is TAB-separated
                String[] cols = line.split("\t", -1);
                if (cols.length < 5) {
                    continue; // malformed line
                }

                // Columns required by assignment
                String geneId   = cols[2].trim(); // DB Object Symbol
                String qualifier = cols[3].trim(); // association qualifier
                String goId     = cols[4].trim(); // GO:xxxxxxx

                // Use only associations WITHOUT qualifier
                if (!qualifier.isEmpty()) {
                    continue;
                }

                // Basic sanity checks
                if (geneId.isEmpty() || goId.isEmpty()) {
                    continue;
                }

                // Store mapping
                mapping.add(goId, geneId);
            }
            return mapping;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
