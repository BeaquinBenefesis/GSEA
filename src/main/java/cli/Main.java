package cli;

import core.AnnotationPropagator;
import core.EnrichmentResultsBuilder;
import core.OverlapAnalyzer;
import io.enrich.DEParser;
import io.mapping.EnsemblMappingLoader;
import io.mapping.GafMappingLoader;
import io.mapping.MappingLoader;
import io.obo.OboParser;
import io.output.EnrichmentWriter;
import io.output.OverlapWriter;
import model.DEDataset;
import model.EnrichmentResults;
import model.GoGraph;
import model.GoToGeneMapping;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        Config config = ArgParser.parse(args);
        OboParser oboParser = new OboParser();
        MappingLoader mappingLoader;
        DEParser deParser = new DEParser();
        AnnotationPropagator annotationPropagator = new AnnotationPropagator();
        EnrichmentResultsBuilder resultsBuilder = new EnrichmentResultsBuilder();
        OverlapAnalyzer overlapAnalyzer = new OverlapAnalyzer();

        if (config.mappingType().equals("go")) {
            mappingLoader = new GafMappingLoader();
        } else {
            mappingLoader = new EnsemblMappingLoader();
        }

        GoGraph ontology = oboParser.parse(config.oboFile(), config.rootNamespace());
        GoToGeneMapping mapping = mappingLoader.load(config.mappingFile());
        DEDataset deDataset = deParser.createDEDataset(config.enrichFile());

        // Restrict mapping to relevant Go Terms
        mapping.filterGos(ontology.getTermIds());

        // Expand mapping to ancestors
        annotationPropagator.expandMapping(ontology, mapping);

        // We only want measured genes associated with the specified namespace of the ontology
        deDataset.filterGenes(mapping.getGenes());

        // Filter terms based on size of associated genes set
        mapping.filterSize(config.minSize(), config.maxSize());

        // Analyze set enrichment
        EnrichmentResults results = resultsBuilder.buildTermUniverse(ontology, mapping, deDataset);
        EnrichmentWriter.writeEnrichmentResults(results, config.outputTsv());

        if (config.overlapOut() != null) {
            OverlapWriter.writeOverlapResults(overlapAnalyzer.analyzeOverlap(ontology, mapping), config.overlapOut());
        }
    }
}