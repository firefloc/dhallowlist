package org.firefloc.dhallowlist;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class DhDimensionAllowlist {

    private static final Logger LOGGER = LoggerFactory.getLogger("dh_dimension_allowlist");
    private static final String ALLOWLIST_PROPERTY = "dh.allowlist.dimensions";
    private static final Path CONFIG_PATH = Path.of("config", "dh-dimension-allowlist.txt");
    private static final List<String> DEFAULT_ALLOWED_DIMENSIONS = List.of(
            "minecraft:overworld",
            "minecraft:the_nether",
            "minecraft:the_end",
            "aether:the_aether"
    );
    private static final LoadedAllowlist LOADED_ALLOWLIST = loadAllowedDimensions();
    private static final Set<String> ALLOWED_DIMENSIONS = LOADED_ALLOWLIST.dimensions();
    private static final String ALLOWLIST_SOURCE = LOADED_ALLOWLIST.source();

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

    public static String describeSource() {
        return ALLOWLIST_SOURCE;
    }

    public static String describeConfigPath() {
        return CONFIG_PATH.toString();
    }

    private static LoadedAllowlist loadAllowedDimensions() {
        String raw = System.getProperty(ALLOWLIST_PROPERTY, "").trim();
        if (!raw.isEmpty()) {
            LinkedHashSet<String> fromProperty = parseDimensionText(raw);
            if (!fromProperty.isEmpty()) {
                return new LoadedAllowlist(Set.copyOf(fromProperty), "jvm-property:" + ALLOWLIST_PROPERTY);
            }
            LOGGER.warn("[DHAllowlist] Ignoring empty JVM override [{}]. Falling back to config file/defaults.", ALLOWLIST_PROPERTY);
        }

        LinkedHashSet<String> fromFile = loadDimensionsFromConfigFile();
        if (!fromFile.isEmpty()) {
            return new LoadedAllowlist(Set.copyOf(fromFile), "config-file:" + CONFIG_PATH);
        }
        return new LoadedAllowlist(Set.copyOf(DEFAULT_ALLOWED_DIMENSIONS), "defaults");
    }

    private static LinkedHashSet<String> loadDimensionsFromConfigFile() {
        ensureConfigFileExists();
        if (!Files.isRegularFile(CONFIG_PATH)) {
            return new LinkedHashSet<>();
        }

        try {
            List<String> lines = Files.readAllLines(CONFIG_PATH, StandardCharsets.UTF_8);
            LinkedHashSet<String> parsed = new LinkedHashSet<>();
            for (String line : lines) {
                String withoutComment = stripComment(line);
                if (withoutComment.isEmpty()) {
                    continue;
                }
                parsed.addAll(parseDimensionText(withoutComment));
            }
            if (parsed.isEmpty()) {
                LOGGER.warn("[DHAllowlist] Config file [{}] has no valid dimensions. Falling back to defaults.", CONFIG_PATH);
            }
            return parsed;
        } catch (IOException e) {
            LOGGER.warn("[DHAllowlist] Failed to read config file [{}]. Falling back to defaults.", CONFIG_PATH, e);
            return new LinkedHashSet<>();
        }
    }

    private static void ensureConfigFileExists() {
        if (Files.exists(CONFIG_PATH)) {
            return;
        }

        try {
            Path parent = CONFIG_PATH.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> defaultConfig = List.of(
                    "# DH Dimension Allowlist",
                    "# One dimension ID per line or comma-separated on a single line.",
                    "# Lines starting with # are comments.",
                    "# JVM override (higher priority): -D" + ALLOWLIST_PROPERTY + "=minecraft:overworld,minecraft:the_nether,minecraft:the_end,aether:the_aether",
                    "",
                    "minecraft:overworld",
                    "minecraft:the_nether",
                    "minecraft:the_end",
                    "aether:the_aether"
            );
            Files.write(CONFIG_PATH, defaultConfig, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            LOGGER.info("[DHAllowlist] Created default config file at [{}].", CONFIG_PATH);
        } catch (FileAlreadyExistsException ignored) {
            // Created concurrently by another thread/process.
        } catch (IOException e) {
            LOGGER.warn("[DHAllowlist] Failed to create default config file [{}].", CONFIG_PATH, e);
        }
    }

    private static String stripComment(String line) {
        int commentIndex = line.indexOf('#');
        String value = commentIndex >= 0 ? line.substring(0, commentIndex) : line;
        return value.trim();
    }

    private static LinkedHashSet<String> parseDimensionText(String raw) {
        LinkedHashSet<String> parsed = new LinkedHashSet<>();
        for (String token : raw.split(",")) {
            String value = token.trim();
            if (!value.isEmpty()) {
                parsed.add(value);
            }
        }
        return parsed;
    }

    private record LoadedAllowlist(Set<String> dimensions, String source) {
    }
}
