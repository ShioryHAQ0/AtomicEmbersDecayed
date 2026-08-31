package com.shiory.atomicembers.material;

import com.shiory.atomicembers.AtomicEmbers;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/** Keeps all KubeJS classes outside the mandatory runtime class path. */
final class MaterialKubeJSBridge {
    private static volatile Method contributionMethod;
    private static volatile boolean resolved;

    private MaterialKubeJSBridge() {}

    static void contribute(MaterialDefinitionCollector collector) {
        if (!ModList.get().isLoaded("kubejs")) return;
        try {
            Method method = contributionMethod;
            if (!resolved) {
                synchronized (MaterialKubeJSBridge.class) {
                    if (!resolved) {
                        method = Class.forName("com.shiory.atomicembers.compat.kubejs.MaterialKubeJSCompat")
                                .getMethod("contribute", MaterialDefinitionCollector.class);
                        contributionMethod = method;
                        resolved = true;
                    }
                }
            }
            if (method != null) method.invoke(null, collector);
        } catch (ReflectiveOperationException exception) {
            AtomicEmbers.LOGGER.error("Failed to collect KubeJS material definitions", exception);
        }
    }
}
