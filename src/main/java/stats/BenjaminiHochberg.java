package stats;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.IntStream;

public class BenjaminiHochberg  {

    public static double[] adjustPVals(double[] pvals) {
        Integer[] idx = IntStream.range(0, pvals.length).boxed().toArray(Integer[]::new);
        Arrays.sort(idx, Comparator.comparingDouble(i -> pvals[i]));
        double[] adj = new double[pvals.length];

        for (int rank = 0; rank < idx.length; rank++) {
            int index = idx[rank];
            adj[index] = Math.min(1, pvals[index] * pvals.length / rank);
        }

        return adj;
    }
}
