package cli;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;


public class ArgParser {

    public static Config parse(String[] args) {
        if (args == null || args.length == 0) {
            throw new IllegalArgumentException(usage());
        }
        for (String a : args) {
            if ("-h".equals(a) || "--help".equals(a)) {
                throw new IllegalArgumentException(usage());
            }
        }

        Map<String, String> kv = new HashMap<>();
        // flags that consume a value
        Set<String> expectsValue = Set.of(
                "-obo", "-root", "-mapping", "-mappingtype", "-enrich", "-o",
                "-minsize", "-maxsize", "-overlapout"
        );

        for (int i = 0; i < args.length; i++) {
            String key = args[i];

            if (!key.startsWith("-")) {
                throw new IllegalArgumentException("Unexpected token: " + key + "\n\n" + usage());
            }
            if (!expectsValue.contains(key)) {
                throw new IllegalArgumentException("Unknown option: " + key + "\n\n" + usage());
            }
            if (i + 1 >= args.length) {
                throw new IllegalArgumentException("Missing value for " + key + "\n\n" + usage());
            }

            String val = args[++i];
            if (val.startsWith("-")) {
                throw new IllegalArgumentException("Missing value for " + key + " (got option " + val + ")\n\n" + usage());
            }
            kv.put(key, val);
        }

        // Required parameters
        Path oboFile = requirePath(kv, "-obo");
        String root = requireString(kv, "-root");
        Path mappingFile = requirePath(kv, "-mapping");
        String mappingType = requireString(kv, "-mappingtype");
        Path enrichFile = requirePath(kv, "-enrich");
        Path outFile = requirePath(kv, "-o");
        int minSize = requireInt(kv, "-minsize");
        int maxSize = requireInt(kv, "-maxsize");
        Path overlapOut = kv.containsKey("-overlapout") ? Paths.get(kv.get("-overlapout")) : null;

        // Validate enums
        root = normalizeRoot(root);
        mappingType = normalizeMappingType(mappingType);

        // Validate size bounds
        if (minSize < 0 || maxSize < 0) {
            throw new IllegalArgumentException("minsize/maxsize must be >= 0.\n\n" + usage());
        }
        if (minSize > maxSize) {
            throw new IllegalArgumentException("minsize must be <= maxsize.\n\n" + usage());
        }

        return new Config(oboFile, root, mappingFile, mappingType, enrichFile, outFile, minSize, maxSize, overlapOut);
    }

    // -------------------- helpers --------------------

    private static Path requirePath(Map<String, String> kv, String key) {
        String v = requireString(kv, key);
        return Paths.get(v);
    }

    private static String requireString(Map<String, String> kv, String key) {
        String v = kv.get(key);
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("Missing required option " + key + "\n\n" + usage());
        }
        return v.trim();
    }

    private static int requireInt(Map<String, String> kv, String key) {
        String v = requireString(kv, key);
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer for " + key + ": " + v + "\n\n" + usage());
        }
    }

    private static String normalizeMappingType(String mt) {
        String v = mt.trim().toLowerCase(Locale.ROOT);
        if (!v.equals("go") && !v.equals("ensembl")) {
            throw new IllegalArgumentException("Invalid -mappingtype: " + mt + " (expected: go|ensembl)\n\n" + usage());
        }
        return v;
    }

    private static String normalizeRoot(String root) {
        String v = root.trim().toLowerCase(Locale.ROOT);
        // accept a few common shorthands
        if (v.equals("bp")) v = "biological_process";
        if (v.equals("mf")) v = "molecular_function";
        if (v.equals("cc")) v = "cellular_component";

        if (!v.equals("biological_process") && !v.equals("molecular_function") && !v.equals("cellular_component")) {
            throw new IllegalArgumentException("Invalid -root: " + root +
                    " (expected: biological_process|molecular_function|cellular_component)\n\n" + usage());
        }
        return v;
    }

    public static String usage() {
        return String.join("\n",
                "Usage:",
                "  java -jar goenrich.jar \\",
                "    -obo <go.obo> \\",
                "    -root <biological_process|molecular_function|cellular_component> \\",
                "    -mapping <mapping_file> \\",
                "    -mappingtype <go|ensembl> \\",
                "    -enrich <diffexp.tsv> \\",
                "    -o <output.tsv> \\",
                "    -minsize <int> \\",
                "    -maxsize <int> \\",
                "    [-overlapout <overlap.tsv>]",
                "",
                "Notes:",
                "  - mappingtype=go expects a gzipped GAF file (e.g. goa_human.gaf.gz).",
                "  - mappingtype=ensembl expects a TSV with columns: ensembl, hgnc, gos (GO ids separated by '—')."
        );
    }
}
