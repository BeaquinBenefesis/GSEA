package stats;

import org.apache.commons.math3.distribution.HypergeometricDistribution;

public class HGDistribution {
    public static double calcPVal(int N, int K, int n, int k) {
        HypergeometricDistribution hg = new HypergeometricDistribution(N, K, n);
        return hg.upperCumulativeProbability(k);
    }
}
