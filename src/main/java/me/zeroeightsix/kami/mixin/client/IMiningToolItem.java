package me.zeroeightsix.kami.mixin.client;

import net.minecraft.world.item.DiggerItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(DiggerItem.class)
public interface IMiningToolItem {

    @Accessor
    float getAttackDamage();

}
