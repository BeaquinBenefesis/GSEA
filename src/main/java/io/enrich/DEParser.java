package io.enrich;

import model.DEDataset;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;

public class DEParser {

    public DEDataset createDEDataset(Path path) {
        DEDataset dataset = new DEDataset();
        try {
            // Read in larger blocks of ~64kb for fewer I/O calls
            BufferedReader reader = new BufferedReader(new FileReader(path.toFile()), 65536);
            String currentLine = reader.readLine();
            String[] wordsArray;
            while (currentLine != null) {

                // GO entry
                if (currentLine.startsWith("#")) {
                    dataset.addGoEntry(currentLine.substring(1));
                    currentLine = reader.readLine();
                    continue;
                }

                // header
                if (currentLine.startsWith("id")) {
                    currentLine = reader.readLine();
                    continue;
                }

                // DE entry
                wordsArray = currentLine.split("\t");
                if (wordsArray.length != 3) throw new RuntimeException("DE line read incorrectly");

                String geneId = wordsArray[0];
                double fc = Double.parseDouble(wordsArray[1]);
                boolean significant = Boolean.parseBoolean(wordsArray[2]);
                dataset.addEntry(geneId, fc, significant);

                currentLine = reader.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found!");
        } catch (IOException e) {
            throw new RuntimeException("Could not read line!");
        }

        return dataset;
    }
}
