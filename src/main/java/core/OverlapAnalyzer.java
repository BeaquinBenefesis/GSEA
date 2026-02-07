package core;

import model.GoGraph;
import model.GoToGeneMapping;
import model.OverlapRecord;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class OverlapAnalyzer {
    public List<OverlapRecord> analyzeOverlap(GoGraph ontology, GoToGeneMapping mapping) {
        String[] goIds = mapping.getGoIds().toArray(String[]::new);
        List<OverlapRecord> records = new LinkedList<>();
        for (int i = 0; i < goIds.length; i++) {
            Set<String> geneSet1 = mapping.getGenes(goIds[i]);
            int size1 = geneSet1.size();
            for (int j = i+1; j < goIds.length; j++) {
                Set<String> geneSet2 = new HashSet<>(mapping.getGenes(goIds[j]));
                int size2 = geneSet2.size();
                geneSet2.retainAll(geneSet1);
                int numOverlapping = geneSet2.size();
                if (numOverlapping > 0) {
                    boolean isRelative = ontology.getAncestors(goIds[i]).contains(goIds[j]) || ontology.getAncestors(goIds[j]).contains(goIds[i]);
                    int pathLength = ontology.LCA(goIds[i], goIds[j]).size();
                    double maxOvPercent = Math.max((double) numOverlapping / size1, (double) numOverlapping / size2) * 100;
                    OverlapRecord record = new OverlapRecord(goIds[i], goIds[j], isRelative, pathLength, numOverlapping, maxOvPercent);
                    records.add(record);
                }
            }
        }
        return records;
    }
}
