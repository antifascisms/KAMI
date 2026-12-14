package me.zeroeightsix.kami.mixin.client;

import net.minecraft.commands.arguments.selector.EntitySelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;

@Mixin(EntitySelector.class)
public interface IEntitySelector {
    @Accessor("playerName")
    String getPlayerName();

    @Accessor("entityUUID")
    UUID getUuid();
}
