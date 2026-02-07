package stats;

import org.apache.commons.math3.stat.inference.KolmogorovSmirnovTest;

public class KolmogorovSmirnov {
    private static final KolmogorovSmirnovTest ks = new KolmogorovSmirnovTest();

    public static double performTest(double[] backgroundDistribution, double[] inSetDistribution) {
        return ks.kolmogorovSmirnovTest(inSetDistribution, backgroundDistribution);
    }

    public static double computeStatistic(double[] backgroundDistribution, double[] inSetDistribution) {
        return ks.kolmogorovSmirnovStatistic(inSetDistribution, backgroundDistribution);
    }
}
