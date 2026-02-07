package core;

import model.*;
import stats.BenjaminiHochberg;
import stats.FishersExactTest;
import stats.HGDistribution;
import stats.KolmogorovSmirnov;

import java.util.Collection;
import java.util.Set;


public class EnrichmentResultsBuilder {

    // N = all measured genes, K = all measured de genes, n = all measured genes in term, k = all measured de genes in term

    public EnrichmentResults buildTermUniverse(GoGraph graph, GoToGeneMapping mapping, DEDataset deDataset) {
        EnrichmentResults results = new EnrichmentResults(mapping.size());
        int counter = 0;
        int N = deDataset.getMeasuredGenes().size();
        int K = deDataset.getSignificantGenes().size();
        Set<String> measuredGenes = deDataset.getMeasuredGenes();
        Set<String> significantGenes = deDataset.getSignificantGenes();

        for (String id : mapping.getGoIds()) {
            Set<String> measuredGenesInTerm = mapping.intersect(id, measuredGenes);
            Set<String> significantGenesInTerm = mapping.intersect(id, significantGenes);

            int n = measuredGenesInTerm.size();
            int k = significantGenesInTerm.size();

            double[] bgDist = deDataset.getFCsExcluding(measuredGenesInTerm);
            double[] inSetDist = deDataset.getFCs(measuredGenesInTerm);
            results.goId[counter] = id;
            results.goName[counter] = graph.getTerm(id).getName();
            results.size[counter] = n;
            results.isTrue[counter] = deDataset.isEnriched(id);
            results.nOverlap[counter] = k;
            results.hg_pval[counter] = HGDistribution.calcPVal(N, K, n, k);
            results.fej_pval[counter] = FishersExactTest.calcPVal(N, K, n, k);
            if (!results.isTrue[counter]) {
                results.shortestPathToATrue[counter] = shortestPathToTrue(graph, id, deDataset.getTrueEnrichedGoEntries()).toString();
            }

            if (measuredGenesInTerm.size() > 1) {
                results.ks_pval[counter] = KolmogorovSmirnov.performTest(bgDist, inSetDist);
                results.ks_stat[counter] = KolmogorovSmirnov.computeStatistic(bgDist, inSetDist);
            }
            counter++;
        }

        results.hg_fdr = BenjaminiHochberg.adjustPVals(results.hg_pval);
        results.fej_fdr = BenjaminiHochberg.adjustPVals(results.fej_pval);
        results.ks_fdr = BenjaminiHochberg.adjustPVals(results.ks_pval);

        return results;
    }


    private LCAPath shortestPathToTrue(GoGraph graph, String go, Collection<String> trueGos) {
        LCAPath minPath = null;

        for (String trueGo : trueGos) {
            LCAPath current = graph.LCA(go, trueGo);
            if (minPath == null || current.size() < minPath.size()) {
                minPath = current;
            }

        }
        return minPath;
    }

}
