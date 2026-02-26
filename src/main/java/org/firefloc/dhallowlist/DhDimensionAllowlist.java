package org.firefloc.dhallowlist;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class DhDimensionAllowlist {

    private static final String ALLOWLIST_PROPERTY = "dh.allowlist.dimensions";
    private static final Set<String> DEFAULT_ALLOWED_DIMENSIONS = Set.of(
            "minecraft:overworld",
            "minecraft:the_nether",
            "minecraft:the_end",
            "aether:the_aether"
    );
    private static final Set<String> ALLOWED_DIMENSIONS = loadAllowedDimensions();

    private DhDimensionAllowlist() {
    }

    public static boolean isAllowed(String dimensionName) {
        if (dimensionName == null) {
            return false;
        }
        return ALLOWED_DIMENSIONS.contains(dimensionName.trim());
    }

    public static String describeAllowedDimensions() {
        return ALLOWED_DIMENSIONS.stream().sorted().collect(Collectors.joining(","));
    }

    private static Set<String> loadAllowedDimensions() {
        String raw = System.getProperty(ALLOWLIST_PROPERTY, "").trim();
        if (raw.isEmpty()) {
            return DEFAULT_ALLOWED_DIMENSIONS;
        }

        LinkedHashSet<String> parsed = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (parsed.isEmpty()) {
            return DEFAULT_ALLOWED_DIMENSIONS;
        }
        return Set.copyOf(parsed);
    }
}
