package dev.litematicastats.data;

import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * After the items of a schematic were replaced, the rendered schematic world still holds the old block
 * entities. This asks Litematica to rebuild all placements of the schematic so that they are created again
 * from the changed data. Looked up by name, because the method names differ slightly between versions.
 */
public final class SchematicRefresh {
    private static final Logger LOGGER = LoggerFactory.getLogger("litematica-stats-all");

    private SchematicRefresh() {
    }

    public static void rebuild(LitematicaSchematic schematic) {
        try {
            Object manager = Class.forName("fi.dy.masa.litematica.data.DataManager")
                    .getMethod("getSchematicPlacementManager").invoke(null);
            for (Method method : manager.getClass().getMethods()) {
                if (method.getName().equals("markAllPlacementsOfSchematicForRebuild") && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isInstance(schematic)) {
                    method.invoke(manager, schematic);
                    return;
                }
            }
            for (Method method : manager.getClass().getMethods()) {
                if ((method.getName().equals("markAllPlacementsForRebuild") || method.getName().equals("rebuildAllPlacements"))
                        && method.getParameterCount() == 0) {
                    method.invoke(manager);
                    return;
                }
            }
            LOGGER.warn("No Litematica method found to rebuild the placements after replacing items");
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Could not rebuild the placements after replacing items: {}", e.toString());
        }
    }
}
