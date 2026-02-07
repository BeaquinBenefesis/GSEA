package cli;

import java.nio.file.Path;

/**
 * @param mappingType "go" or "ensembl"
 * @param overlapOut  nullable
 */
public record Config(Path oboFile, String rootNamespace, Path mappingFile, String mappingType, Path enrichFile,
                     Path outputTsv, int minSize, int maxSize, Path overlapOut) {
}
