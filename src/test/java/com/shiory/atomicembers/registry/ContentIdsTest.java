package com.shiory.atomicembers.registry;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ContentIdsTest {
    @Test
    void legacyCatalogHasExpectedCountsAndNoDuplicates() {
        assertUnique(ContentIds.LEGACY_FLUIDS, 8);
        assertUnique(ContentIds.LEGACY_BLOCKS, 23);
        assertUnique(ContentIds.LEGACY_ITEMS, 33);
        assertUnique(ContentIds.LEGACY_BLOCK_ENTITY_TYPES, 8);
    }

    @Test
    void centrifugeIdsAreNewRatherThanLegacyAliases() {
        assertFalse(ContentIds.LEGACY_BLOCKS.contains(ContentIds.CENTRIFUGE_CORE));
        assertFalse(ContentIds.LEGACY_BLOCK_ENTITY_TYPES.contains(
                ContentIds.CENTRIFUGE_CORE_BLOCK_ENTITY));
    }

    private static void assertUnique(List<String> ids, int expectedCount) {
        assertEquals(expectedCount, ids.size());
        assertEquals(ids.size(), new HashSet<>(ids).size());
    }
}
