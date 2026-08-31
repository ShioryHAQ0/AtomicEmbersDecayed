package com.shiory.atomicembers.compat.kubejs;

import com.shiory.atomicembers.material.MaterialDefinitionCollector;
import dev.latvian.mods.kubejs.event.EventJS;

import java.util.Map;

public final class MaterialEventJS extends EventJS {
    private final MaterialDefinitionCollector collector;

    MaterialEventJS(MaterialDefinitionCollector collector) {
        this.collector = collector;
    }

    public void itemRadiation(String itemOrTag, double radiationPerItem) {
        collector.item(itemOrTag, radiationPerItem);
    }

    public void fluidMaterial(String fluidOrTag, double radiationPerBucket,
                              double reactivity, double specificHeatCapacity) {
        collector.fluid(fluidOrTag, radiationPerBucket, reactivity, specificHeatCapacity);
    }

    public void fluidMaterial(String fluidOrTag, Map<?, ?> properties) {
        collector.fluid(fluidOrTag,
                number(properties, "radiationPerBucket", "radiation_per_bucket"),
                number(properties, "reactivity"),
                number(properties, "specificHeatCapacity", "specific_heat_capacity"));
    }

    private static double number(Map<?, ?> values, String... names) {
        for (String name : names) {
            Object value = values.get(name);
            if (value instanceof Number number) return number.doubleValue();
            if (value != null) return Double.parseDouble(value.toString());
        }
        return 0.0D;
    }
}
