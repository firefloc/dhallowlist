package org.firefloc.dhallowlist;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DhAllowlistMod implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("dh_dimension_allowlist");

    @Override
    public void onInitialize() {
        LOGGER.info(
                "[DHAllowlist] Enabled dimensions (source: {}): [{}]",
                DhDimensionAllowlist.describeSource(),
                DhDimensionAllowlist.describeAllowedDimensions()
        );
        LOGGER.info(
                "[DHAllowlist] Config file path: [{}] (used when no JVM override is provided).",
                DhDimensionAllowlist.describeConfigPath()
        );
    }
}
