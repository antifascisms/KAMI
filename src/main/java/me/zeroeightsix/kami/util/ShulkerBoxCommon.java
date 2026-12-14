package me.zeroeightsix.kami.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class ShulkerBoxCommon {

    public static boolean isShulkerBox(Item item) {
        return item instanceof BlockItem && isShulkerBox(((BlockItem) item).getBlock());
    }

    public static boolean isShulkerBox(Block block) {
        return block instanceof ShulkerBoxBlock;
    }

}
