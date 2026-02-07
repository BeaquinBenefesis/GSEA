package model;

import java.util.*;

public class GoGraph {
    private final Map<String, GoTerm> byId = new HashMap<>();
    private final Map<String, Set<String>> cachedAncestors = new HashMap<>();
    // Used for LCA algorithm
    private boolean depthsAssigned = false;
    private final HashMap<String, Integer> depths = new HashMap<>();
    private final HashMap<String, String> parents = new HashMap<>();

    public void addTerm(GoTerm newTerm) {
        byId.computeIfAbsent(newTerm.getId(), s -> newTerm);
    }

    public GoTerm getTerm(String id) {
        return byId.getOrDefault(id, null);
    }

    public GoTerm getOrCreate(String id, String name) {
        return  byId.computeIfAbsent(id, s -> new GoTerm(id, name));
    }

    public boolean hasTerm(String id) {
        return byId.containsKey(id);
    }

    public Set<String> getAncestors(String id) {
        GoTerm term = byId.get(id);
        if (term == null) return Collections.emptySet();

        if(cachedAncestors.containsKey(id)) {
            return cachedAncestors.get(id);
        }

        Set<String> ancestorIds = new HashSet<>();
        ancestorIds.add(term.getId());
        getAncestors(term, ancestorIds);
        cachedAncestors.put(id, ancestorIds);
        return ancestorIds;
    }

    private void getAncestors(GoTerm current, Set<String> found) {
        for (GoTerm parent : current.getParents()) {
            found.add(parent.getId());
            getAncestors(parent, found);
        }
    }

    private void assignTermDepth() {

        // Find root
        GoTerm root = null;
        for (GoTerm term : byId.values()) {
            if (term.getParents().isEmpty()) {
                root = term;
                break;
            }
        }
        if (root == null) throw new RuntimeException("Ontology is not acyclic");
        assignTermDepth(root, 0, new HashSet<>());
        depthsAssigned = true;
    }

    private void assignTermDepth(GoTerm current,
                                 int currentDepth,
                                 HashSet<String> visited) {
        visited.add(current.getId());
        for (GoTerm child : current.getChildren()) {
            if (!visited.contains(child.getId())) {
                depths.put(child.getId(), currentDepth+1);
                parents.put(child.getId(), current.getId());
                assignTermDepth(child, currentDepth+1, visited);
            }
        }
    }

    public List<String> getParents(String goId) {
        return byId.get(goId).getParents().stream().map(GoTerm::getId).toList();
    }

    public LCAPath LCA(String startId, String destId) {
        HashMap<String, String> startPrev = new HashMap<>();
        HashMap<String, String> destPrev = new HashMap<>();
        HashMap<String, Integer> distFromStart = new HashMap<>();
        HashMap<String, Integer> distFromDest = new HashMap<>();
        HashSet<String> intersection = new HashSet<>();
        HashSet<String> startVisited = new HashSet<>();
        HashSet<String> destVisited = new HashSet<>();
        ArrayDeque<String> startQueue = new ArrayDeque<>();
        ArrayDeque<String> destQueue = new ArrayDeque<>();
        startQueue.addLast(startId);
        destQueue.addLast(destId);
        startVisited.add(startId);
        destVisited.add(destId);
        distFromStart.put(startId, 0);
        distFromDest.put(destId, 0);

        while (!(startQueue.isEmpty() && destQueue.isEmpty())) {
            startQueue = exploreParents(startVisited, startQueue, startPrev, distFromStart);
            destQueue = exploreParents(destVisited, destQueue, destPrev, distFromDest);
            intersection = intersect(startVisited, destVisited);
        }
        String lca = "";
        int minPathLength = Integer.MAX_VALUE;
        for (String commonAncestor : intersection) {
            int currentPathLength = distFromStart.get(commonAncestor) + distFromDest.get(commonAncestor);
            if (currentPathLength < minPathLength) {
                lca = commonAncestor;
                minPathLength = currentPathLength;
            }
        }
        LCAPath path = new LCAPath();
        path.setLCA(byId.get(lca).getName());

        LinkedList<String> startPath = new LinkedList<>();
        String current = startPrev.getOrDefault(lca, null);
        while (current != null) {
            startPath.addFirst(byId.get(current).getName());
            current = startPrev.getOrDefault(current, null);
        }

        LinkedList<String> destPath = new LinkedList<>();
        current = destPrev.getOrDefault(lca, null);
        while (current != null) {
            destPath.addFirst(byId.get(current).getName());
            current = destPrev.getOrDefault(current, null);
        }

        path.setStartPath(startPath);
        path.setDestPath(destPath);

        return path;
    }

    private ArrayDeque<String> exploreParents(HashSet<String> visited,
                                              ArrayDeque<String> queue,
                                              HashMap<String, String> prev,
                                              HashMap<String, Integer> distances) {
        ArrayDeque<String> newQueue = new ArrayDeque<>();
        while (!queue.isEmpty()) {
            String current = queue.pollFirst();
            int currentDistance = distances.get(current);
            for (String parent : getParents(current)) {
                if (!visited.contains(parent)) {
                    visited.add(parent);
                    prev.put(parent, current);
                    distances.put(parent, currentDistance+1);
                    newQueue.addLast(parent);
                }
            }
        }
        return newQueue;
    }

    private HashSet<String> intersect(HashSet<String> set1, HashSet<String> set2) {
        HashSet<String> intersection = new HashSet<>();
        for (String elem : set1) {
            if (set2.contains(elem)) {
                intersection.add(elem);
            }
        }
        return intersection;
    }

//    //
//    public LinkedList<String> shortestPathToAncestor(String startId, String ancestor) {
//        Set<String> visited = new HashSet<>();
//        ArrayDeque<String> queue = new ArrayDeque<>();
//        visited.add(startId);
//        queue.addLast(startId);
//        while (!queue.isEmpty()) {
//            String current = queue.pollFirst();
//            if (current.)
//            if (!visited.contains(current)) {
//
//            }
//        }
//    }


    public Set<String> getTermIds() {
        return byId.keySet();
    }

}
