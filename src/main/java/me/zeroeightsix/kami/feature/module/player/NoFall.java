package me.zeroeightsix.kami.feature.module.player;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.PacketEvent;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.mixin.client.IPlayerMoveC2SPacket;
import me.zeroeightsix.kami.util.EntityUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
@Module.Info(category = Module.Category.PLAYER, description = "Prevents fall damage", name = "NoFall")
public class NoFall extends Module {

    @Setting
    private boolean packet = false;
    @Setting
    private boolean bucket = true;
    @Setting
    private int distance = 15;

    private long last = 0;

    @EventHandler
    public Listener<PacketEvent.Send> sendListener = new Listener<>(event -> {
        if (event.getPacket() instanceof ServerboundMovePlayerPacket && packet) {
            ((IPlayerMoveC2SPacket) event.getPacket()).setOnGround(true);
        }
    });

    @EventHandler
    public Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        LocalPlayer player = event.getPlayer();
        ClientLevel world = event.getWorld();
        if (bucket && player.fallDistance >= distance && !EntityUtil.isAboveWater(player) && System.currentTimeMillis() - last > 10) {
            Vec3 posVec = player.position();
            ClipContext context = new ClipContext(posVec, posVec.add(0, -distance, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
            BlockHitResult result = world.clip(context);
            if (result != null && result.getType() == HitResult.Type.BLOCK) {
                InteractionHand hand = InteractionHand.MAIN_HAND;
                if (player.getOffhandItem().getItem() == Items.WATER_BUCKET) hand = InteractionHand.OFF_HAND;
                else if (player.getMainHandItem().getItem() != Items.WATER_BUCKET) {
                    for (int i = 0; i < 9; i++)
                        if (player.getInventory().getItem(i).getItem() == Items.WATER_BUCKET) {
                            player.getInventory().setSelectedSlot(i);
                            player.setXRot(90);
                            last = System.currentTimeMillis();
                            return;
                        }
                    return;
                }

                player.setXRot(90);
                assert mc.gameMode != null;
                mc.gameMode.useItem(player, hand);
                last = System.currentTimeMillis();
            }
        }
    });
}
