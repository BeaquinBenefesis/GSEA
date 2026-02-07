package stats;

import org.apache.commons.math3.distribution.HypergeometricDistribution;

public class FishersExactTest {

    public static double calcPVal(int N, int K, int n, int k) {
        HypergeometricDistribution hg = new HypergeometricDistribution(N - 1, K - 1, n - 1);
        return hg.upperCumulativeProbability(k-1);
    }
}
