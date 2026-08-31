package com.shiory.atomicembers.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public interface AtomicEmbersKubeJSEvents {
    EventGroup GROUP = EventGroup.of("AtomicEmbersEvents");
    EventHandler MATERIALS = GROUP.server("materials", () -> MaterialEventJS.class);
}
