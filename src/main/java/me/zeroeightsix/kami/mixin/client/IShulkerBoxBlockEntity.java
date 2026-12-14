package me.zeroeightsix.kami.mixin.client;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ShulkerBoxBlockEntity.class)
public interface IShulkerBoxBlockEntity {
    @Invoker("createMenu")
    AbstractContainerMenu invokeCreateScreenHandler(int syncId, Inventory playerInventory);
}
