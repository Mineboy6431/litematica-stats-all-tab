package dev.litematicastats.data;

import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.List;
import java.util.Map;

/**
 * Replaces one item type by another everywhere in the containers of a schematic: inventories of block
 * entities and container entities, single item holders (jukeboxes, lecterns, item frames) and items stored
 * inside other items (shulker boxes, bundles). Slots and counts are kept; the count is reduced when the new
 * item has a smaller maximum stack size.
 */
public final class ItemReplacer {
    private static final String[] BLOCK_ENTITY_SINGLE_ITEM_KEYS = {"RecordItem", "item", "Book"};
    private static final String[] ENTITY_SINGLE_ITEM_KEYS = {"Item", "item"};

    private ItemReplacer() {
    }

    public record Result(int containers, int stacks) {
    }

    public static Result replace(LitematicaSchematic schematic, String fromId, String toId, int toMaxStack) {
        int containers = 0;
        int stacks = 0;
        for (String region : schematic.getAreas().keySet()) {
            Map<BlockPos, CompoundTag> blockEntities = schematic.getBlockEntityMapForRegion(region);
            if (blockEntities != null) {
                for (CompoundTag tag : blockEntities.values()) {
                    int changed = replaceInHolder(tag, BLOCK_ENTITY_SINGLE_ITEM_KEYS, fromId, toId, toMaxStack);
                    if (changed > 0) {
                        containers++;
                        stacks += changed;
                    }
                }
            }
            List<LitematicaSchematic.EntityInfo> entities = schematic.getEntityListForRegion(region);
            if (entities != null) {
                for (LitematicaSchematic.EntityInfo info : entities) {
                    int changed = replaceInHolder(info.nbt, ENTITY_SINGLE_ITEM_KEYS, fromId, toId, toMaxStack);
                    if (changed > 0) {
                        containers++;
                        stacks += changed;
                    }
                }
            }
        }
        return new Result(containers, stacks);
    }

    private static int replaceInHolder(CompoundTag tag, String[] singleItemKeys, String fromId, String toId, int toMaxStack) {
        int changed = 0;
        if (tag.contains("Items", 9)) {
            ListTag items = tag.getList("Items", 10);
            for (int i = 0; i < items.size(); i++) {
                changed += replaceInItem(items.getCompound(i), fromId, toId, toMaxStack);
            }
        }
        for (String key : singleItemKeys) {
            if (tag.contains(key, 10)) {
                changed += replaceInItem(tag.getCompound(key), fromId, toId, toMaxStack);
            }
        }
        return changed;
    }

    private static int replaceInItem(CompoundTag item, String fromId, String toId, int toMaxStack) {
        int changed = 0;
        if (fromId.equals(item.getString("id"))) {
            item.putString("id", toId);
            if (item.contains("Count", 99) && item.getByte("Count") > toMaxStack) {
                item.putByte("Count", (byte) toMaxStack);
            }
            changed++;
        }
        if (item.contains("tag", 10)) {
            CompoundTag tag = item.getCompound("tag");
            if (tag.contains("BlockEntityTag", 10)) {
                changed += replaceInHolder(tag.getCompound("BlockEntityTag"), new String[0], fromId, toId, toMaxStack);
            }
            if (tag.contains("Items", 9)) {
                ListTag items = tag.getList("Items", 10);
                for (int i = 0; i < items.size(); i++) {
                    changed += replaceInItem(items.getCompound(i), fromId, toId, toMaxStack);
                }
            }
        }
        return changed;
    }
}
