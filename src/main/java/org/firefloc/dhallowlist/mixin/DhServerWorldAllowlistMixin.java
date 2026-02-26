package org.firefloc.dhallowlist.mixin;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.firefloc.dhallowlist.DhAllowlistMod;
import org.firefloc.dhallowlist.DhDimensionAllowlist;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.seibel.distanthorizons.core.world.DhServerWorld", remap = false)
public abstract class DhServerWorldAllowlistMixin {

    @Unique
    private static final Set<String> LOGGED_BLOCKED_DIMENSIONS = ConcurrentHashMap.newKeySet();

    @Inject(
            method = "getOrLoadLevel(Lcom/seibel/distanthorizons/core/wrapperInterfaces/world/ILevelWrapper;)Lcom/seibel/distanthorizons/core/level/DhServerLevel;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void dhAllowlist$blockDisallowedDhLevelLoad(@Coerce Object levelWrapper, CallbackInfoReturnable<Object> cir) {
        String dimensionName = extractDimensionName(levelWrapper);
        if (dimensionName == null || dimensionName.isEmpty()) {
            return;
        }

        if (DhDimensionAllowlist.isAllowed(dimensionName)) {
            return;
        }

        if (LOGGED_BLOCKED_DIMENSIONS.add(dimensionName)) {
            DhAllowlistMod.LOGGER.info(
                    "[DHAllowlist] Blocking DH for dimension [{}]. Allowed: [{}]",
                    dimensionName,
                    DhDimensionAllowlist.describeAllowedDimensions()
            );
        }
        cir.setReturnValue(null);
    }

    @Unique
    private static String extractDimensionName(Object levelWrapper) {
        if (levelWrapper == null) {
            return null;
        }

        try {
            Method method = levelWrapper.getClass().getMethod("getDimensionName");
            Object value = method.invoke(levelWrapper);
            if (value instanceof String name) {
                return name;
            }
        } catch (ReflectiveOperationException ignored) {
            // Fail-open if DH internals change.
        }

        return null;
    }
}
