package model;

import java.util.LinkedList;


public class LCAPath {
    private LinkedList<String> startPath;
    private LinkedList<String> destPath;
    private String lca;


   public void setStartPath(LinkedList<String> startPath) {
       this.startPath = startPath;
   }

   public void setDestPath(LinkedList<String> destPath) {
       this.destPath = destPath;
   }

    public void setLCA(String id) {
        lca = id;
    }

    public int size() {
        if (startPath.isEmpty() && destPath.isEmpty()) return 0;
        return startPath.size() + destPath.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String id : startPath) {
            sb.append(id).append('|');
        }
        sb.append(lca).append(" * ");
        for (String id : destPath.reversed()) {
            sb.append('|').append(id);
        }
        return sb.toString();
    }
}
