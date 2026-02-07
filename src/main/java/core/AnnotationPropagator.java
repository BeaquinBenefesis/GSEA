package core;

import model.GoGraph;
import model.GoToGeneMapping;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AnnotationPropagator {
    public void expandMapping(GoGraph graph, GoToGeneMapping mapping) {
        HashMap<String, Set<String>> additions = new HashMap<>();
        for (Map.Entry<String, Set<String>> map : mapping.getMapping().entrySet()) {
            String goId = map.getKey();
            Set<String> genes = map.getValue();
            Set<String> ancestors = graph.getAncestors(goId);
            for (String ancestor : ancestors) {
                additions.computeIfAbsent(ancestor, s -> new HashSet<>()).addAll(genes);
            }
        }

        for (Map.Entry<String, Set<String>> entry : additions.entrySet()) {
            mapping.addGenes(entry.getKey(), entry.getValue());
        }
    }
}
