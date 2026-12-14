@file:Suppress("CAST_NEVER_SUCCEEDS")

package me.zeroeightsix.kami.mixin.extend

import com.mojang.blaze3d.platform.InputConstants
import io.github.fablabsmc.fablabs.api.fiber.v1.exception.RuntimeFiberException
import io.github.fablabsmc.fablabs.api.fiber.v1.tree.ConfigLeaf
import it.unimi.dsi.fastutil.ints.Int2ObjectMap
import me.zeroeightsix.kami.mixin.client.ICamera
import me.zeroeightsix.kami.mixin.client.IInputUtilType
import me.zeroeightsix.kami.mixin.client.IMinecraftClient
import me.zeroeightsix.kami.mixin.duck.CanDisableCaching
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.player.ClientInput
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3

fun Minecraft.openChatScreen(text: String) = this.gui.setScreen(net.minecraft.client.gui.screens.ChatScreen(text, false))

fun InputConstants.Type.getMap(): Int2ObjectMap<InputConstants.Key> = (this as IInputUtilType).map

// `i` prefix as in 'interface'. This is because the signatures otherwise clashes with those from minecraft.
// The compiler accepts this, but complains, so we make it happy by prepending 'i'.
var Camera.ipos: Vec3
    get() = position()
    set(value) = (this as ICamera).callSetPos(value)

fun Camera.setRotation(yaw: Float, pitch: Float) = (this as ICamera).callSetRotation(yaw, pitch)

fun ClientInput.update(from: ClientInput) = (this as ExtendedInput).update(from)

fun ClientInput.copy(): ClientInput = (this as ExtendedInput).copy()

fun ClientInput.setMoveVector(vec: Vec2) = (this as ExtendedInput).setMoveVector(vec)

var Minecraft.itemUseCooldown: Int
    get() = (this as IMinecraftClient).itemUseCooldown
    set(value) = (this as IMinecraftClient).setItemUseCooldown(value)

fun <T> ConfigLeaf<T>.disableCaching() {
    if (this !is CanDisableCaching)
        throw RuntimeFiberException("Can not disable caching on a config leaf that does not support it")

    this.isCachingDisabled = true
}
