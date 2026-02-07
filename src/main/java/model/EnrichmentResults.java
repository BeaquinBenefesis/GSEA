package model;

public class EnrichmentResults {
    public int resultsSize;
    public String[] goId;
    public String[] goName;
    public int[] size;
    public boolean[] isTrue;
    public int[] nOverlap;
    public double[] hg_pval;
    public double[] hg_fdr;
    public double[] fej_pval;
    public double[] fej_fdr;
    public double[] ks_stat;
    public double[] ks_pval;
    public double[] ks_fdr;
    public String[] shortestPathToATrue;

    public EnrichmentResults(int resultsSize) {
        this.resultsSize = resultsSize;
        goId = new String[resultsSize];
        goName = new String[resultsSize];
        size = new int[resultsSize];
        isTrue = new boolean[resultsSize];
        nOverlap = new int[resultsSize];
        hg_pval = new double[resultsSize];
        hg_fdr = new double[resultsSize];
        fej_pval = new double[resultsSize];
        fej_fdr = new double[resultsSize];
        ks_stat = new double[resultsSize];
        ks_pval = new double[resultsSize];
        ks_fdr = new double[resultsSize];
        shortestPathToATrue = new String[resultsSize];
    }

    public String getResultsRow(int index) {
        StringBuilder sb = new StringBuilder();
        sb.append(goId[index]).append('\t')
                .append(goName[index]).append('\t')
                .append(size[index]).append('\t')
                .append(isTrue[index]).append('\t')
                .append(nOverlap[index]).append('\t')
                .append(hg_pval[index]).append('\t')
                .append(hg_fdr[index]).append('\t')
                .append(fej_pval[index]).append('\t')
                .append(fej_fdr[index]).append('\t')
                .append(ks_stat[index]).append('\t')
                .append(ks_pval[index]).append('\t')
                .append(ks_fdr[index]).append('\t')
                .append(shortestPathToATrue[index] == null ? "" : shortestPathToATrue[index]);
        return sb.toString();
    }

}
