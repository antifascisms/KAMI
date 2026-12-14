package me.zeroeightsix.kami.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
public class Wrapper {

    public static Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }
    public static LocalPlayer getPlayer() {
        return getMinecraft().player;
    }
    public static Level getWorld() {
        return getMinecraft().world;
    }

}
