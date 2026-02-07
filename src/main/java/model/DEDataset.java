package model;

import java.util.*;

public class DEDataset {
    private Map<String, DERecord> byGene = new HashMap<>();
    private Set<String> measuredGenes = new HashSet<>();
    private Set<String> significantGenes = new HashSet<>();
    private Set<String> trueEnrichedGoEntries = new HashSet<>();

    public void addEntry(String geneId, double fc, boolean significant) {
        byGene.computeIfAbsent(geneId, s -> new DERecord(geneId, fc, significant));
        measuredGenes.add(geneId);
        if (significant) significantGenes.add(geneId);
    }

    public void filterGenes(Set<String> filter) {
        Map<String, DERecord> byGeneNew = new HashMap<>();
        for (DERecord geneRecord : byGene.values()) {
            if (filter.contains(geneRecord.geneId())) {
                byGeneNew.put(geneRecord.geneId(), geneRecord);
            }
        }
        measuredGenes.retainAll(filter);
        significantGenes.retainAll(filter);
        byGene = byGeneNew;
    }

    public boolean isEnriched(String goId) {
        return trueEnrichedGoEntries.contains(goId);
    }

    public Set<String> getMeasuredGenes() {
        return measuredGenes;
    }

    public Set<String> getSignificantGenes() {
        return significantGenes;
    }

    public void addGoEntry(String id) {
        trueEnrichedGoEntries.add(id);
    }

    public double[] getFCs(Collection<String> geneIds) {
        double[] fcs = new double[geneIds.size()];
        int counter = 0;
        for (String geneId : geneIds) {
            fcs[counter++] = byGene.get(geneId).fc();
        }
        return fcs;
    }

    public double[] getFCsExcluding(Collection<String> excludedGeneIds) {
        List<Double> fcs = new ArrayList<>();
        for (DERecord record : byGene.values()) {
            if (!excludedGeneIds.contains(record.geneId())) {
                fcs.add(record.fc());
            }
        }
        return fcs.stream().mapToDouble(d -> d).toArray();
    }

    public Set<String> getTrueEnrichedGoEntries() {
        return trueEnrichedGoEntries;
    }
}
