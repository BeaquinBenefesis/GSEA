package io.obo;

import model.GoGraph;
import model.GoTerm;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

public class OboParser {
    public GoGraph parse(Path path, String requiredNameSpace) {
        try {
            // Read in larger blocks of ~64kb for fewer I/O calls
            BufferedReader reader = new BufferedReader(new FileReader(path.toFile()), 65536);
            String currentLine = reader.readLine();
            GoGraph graph = new GoGraph();
            while (currentLine != null) {
                List<String> termLines = getNextTermLines(reader, currentLine);

                // No more terms found
                if (termLines == null) {
                    break;
                }

                // Extract all attributes of a term
                String id = "";
                String name = "";
                String nameSpace = "";
                ArrayList<String> parendIds = new ArrayList<>();
                ArrayList<String> parentNames = new ArrayList<>();
                boolean obsolete = false;

                for (String line : termLines) {
                    String[] wordsArray = line.split(": ");
                    String attributeName = wordsArray[0];
                    String attribute = wordsArray[1].trim();

                    switch (attributeName) {
                        case "id":
                            id = attribute;
                            break;
                        case "name":
                            name = attribute;
                            break;
                        case "namespace":
                            nameSpace = attribute;
                            break;
                        case "is_a":
                            String[] parentData = attribute.split(" ! ");
                            if (parentData.length != 2)
                                throw new RuntimeException("Parent data parsed incorrectly: " + line);
                            parendIds.add(parentData[0].trim());
                            parentNames.add(parentData[1].trim());
                            break;
                        case "is_obsolete":
                            obsolete = true;
                    }
                }

                // Invalid term
                if (obsolete || !requiredNameSpace.equals(nameSpace)) {
                    currentLine = reader.readLine();
                    continue;
                }

                // Create/find term, add to graph
                GoTerm term = graph.getOrCreate(id, name);

                // Add all parent-children relations
                for (int i = 0; i < parentNames.size(); i++) {
                    GoTerm parentTerm = graph.getOrCreate(parendIds.get(i), parentNames.get(i));
                    term.addParent(parentTerm);
                    parentTerm.addChild(term);
                }
                currentLine = reader.readLine();
            }
            return graph;
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found!");
        } catch (IOException e) {
            throw new RuntimeException("Could not read line!");
        }
    }

    private List<String> getNextTermLines(BufferedReader reader, String currentLine) throws IOException {
        while(currentLine != null && !currentLine.startsWith("[Term]")) {
            currentLine = reader.readLine();
        }
        if (currentLine == null) return null; // No more terms

        // Skip [Term] line
        currentLine = reader.readLine();
        ArrayList<String> lines = new ArrayList<>();
        while(!currentLine.isEmpty()) {
            lines.add(currentLine);
            currentLine = reader.readLine();
        }
        return lines;
    }

}
