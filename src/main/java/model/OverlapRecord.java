package model;

public record OverlapRecord(String goTerm1, String goTerm2, boolean isRelative, int pathLength, int numOverlapping, double maxOvPercent) {


    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(goTerm1).append('\t')
                .append(goTerm2).append('\t')
                .append(isRelative).append('\t')
                .append(pathLength).append('\t')
                .append(numOverlapping).append('\t')
                .append(maxOvPercent);
        return sb.toString();
    }
}
