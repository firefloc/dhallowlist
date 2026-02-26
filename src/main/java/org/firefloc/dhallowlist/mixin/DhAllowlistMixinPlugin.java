package org.firefloc.dhallowlist.mixin;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class DhAllowlistMixinPlugin implements IMixinConfigPlugin {

    private static final String DH_SERVER_WORLD_CLASS =
            "com.seibel.distanthorizons.core.world.DhServerWorld";

    private final boolean dhPresent = classResourceExists(DH_SERVER_WORLD_CLASS);

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.dhPresent;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static boolean classResourceExists(String className) {
        String resourcePath = className.replace('.', '/') + ".class";
        ClassLoader loader = DhAllowlistMixinPlugin.class.getClassLoader();
        return loader.getResource(resourcePath) != null;
    }
}
