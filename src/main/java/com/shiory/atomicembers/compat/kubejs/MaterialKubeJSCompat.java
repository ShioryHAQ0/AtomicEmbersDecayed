package com.shiory.atomicembers.compat.kubejs;

import com.shiory.atomicembers.material.MaterialDefinitionCollector;
import dev.latvian.mods.kubejs.script.ScriptType;

public final class MaterialKubeJSCompat {
    private MaterialKubeJSCompat() {}

    public static void contribute(MaterialDefinitionCollector collector) {
        if (AtomicEmbersKubeJSEvents.MATERIALS.hasListeners()) {
            AtomicEmbersKubeJSEvents.MATERIALS.post(
                    ScriptType.SERVER, new MaterialEventJS(collector));
        }
    }
}
