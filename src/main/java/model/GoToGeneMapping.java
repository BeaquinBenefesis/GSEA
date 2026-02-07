package model;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class GoToGeneMapping {
    private HashMap<String, Set<String>> goToGenes = new HashMap<>();

    public void add(String goId, String geneId) {
        Set<String> geneSet = goToGenes.computeIfAbsent(goId, s -> new HashSet<>());
        geneSet.add(geneId);
    }

    public Set<String> getGenes() {
        Set<String> res = new HashSet<>();
        for (Set<String> genes : goToGenes.values()) {
            res.addAll(genes);
        }
        return res;
    }

    public HashMap<String, Set<String>> getMapping() {
        return goToGenes;
    }

    public Set<String> getGenes(String goId) {
        return goToGenes.getOrDefault(goId, null);
    }

    public void addGenes(String goId, Collection<String> genes) {
        Set<String> geneSet = goToGenes.computeIfAbsent(goId, s -> new HashSet<>());
        geneSet.addAll(genes);
    }

    // Only include Gos in filter
    public void filterGos(Set<String> filter) {
        Set<String> goIds = goToGenes.keySet();
        HashMap<String, Set<String>> filtered = new HashMap<>(goToGenes.size()/2);
        for (String goId : goIds) {
            if (filter.contains(goId)) {
                filtered.put(goId, getGenes(goId));
            }
        }
        goToGenes = filtered;
    }

    public void filterSize(int minSize, int maxSize) {
        Set<String> goIds = goToGenes.keySet();
        HashMap<String, Set<String>> filtered = new HashMap<>();
        for (String goId : goIds) {
            Set<String> geneSet = getGenes(goId);
            int size = geneSet.size();
            if (size >= minSize && size <= maxSize) {
                filtered.put(goId, getGenes(goId));
            }
        }
        goToGenes = filtered;
    }

    public int getGeneSetSize(String goId) {
        return goToGenes.get(goId).size();
    }

    public Set<String> intersect(String goId, Set<String> genes) {
        Set<String> smallerSet;
        Set<String> largerSet;
        Set<String> genesInMap = getGenes(goId);

        if (genes.size() > genesInMap.size()) {
            largerSet = genes;
            smallerSet = genesInMap;
        } else {
            largerSet = genesInMap;
            smallerSet = genes;
        }

        Set<String> res = new HashSet<>();
        for (String geneId : smallerSet) {
            if (largerSet.contains(geneId)) {
                res.add(geneId);
            }
        }
        return res;
    }

    public int size() {
        return goToGenes.size();
    }

    public Set<String> getGoIds() {
        return goToGenes.keySet();
    }

}
