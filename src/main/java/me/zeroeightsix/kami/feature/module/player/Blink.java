package me.zeroeightsix.kami.feature.module.player;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.PacketEvent;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.util.Texts;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundAddPlayerPacket;
import net.minecraft.ChatFormatting;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Queue;
@Module.Info(name = "Blink", category = Module.Category.PLAYER)
public class Blink extends Module {
    @Setting(comment = "Will not attempt to send packets if you are more than 10 blocks away from where you blinked")
    private boolean isCancelable = true;
    @Setting(comment = "Withhold all packets, not only Movement Packets")
    private boolean withholdAllPackets = true;
    @Setting(comment = "How many packets are allowed to be cached before they all get canceled")
    private @Setting.Constrain.Range(min = 20d, max = 200d, step = Double.MIN_VALUE) int maxPacketAmount = 50;

    @Setting(comment = "Send packets gradually instead of all at once")
    private boolean gradualPacketMode = false;
    @Setting(comment = "The percent of cached packets to send per tick")
    private @Setting.Constrain.Range(min = 1d, max = 100d, step = Double.MIN_VALUE) int percentOfPacketsPerTick = 50;

    private RemotePlayer clonedPlayer; // Fake Player when player blinked
    Queue<Packet> packets = new ArrayDeque<>(); // Create list to hold our packets
    private float packetsPerClump = 0;
    static int FAKE_PLAYER_ID = -68419;

    @EventHandler
    public Listener<PacketEvent.Send> listener = new Listener<>(event -> {
        // We don't want to withhold login packets if a player logs out with blink enabled
        if (event.getPacket() instanceof ServerboundMovePlayerPacket || (withholdAllPackets && mc.world != null && !(event.getPacket() instanceof ClientboundRespawnPacket) && !(event.getPacket() instanceof ClientboundAddPlayerPacket))) {
            event.cancel();
            packets.add(event.getPacket());

            // Create a sense of urgency to unblink when approaching packet threshold
            ChatFormatting packetColor = ChatFormatting.WHITE;
            if (packets.size() > maxPacketAmount*(0.6f)) packetColor = ChatFormatting.YELLOW;
            if (packets.size() > maxPacketAmount) packetColor = ChatFormatting.RED;

            // Shows up above hotbar
            mc.player.sendMessage(Texts.f(ChatFormatting.WHITE, Texts.append(
                    Texts.lit("Packets "),
                    Texts.flit(packetColor, Integer.toString(packets.size())),
                    Texts.flit(ChatFormatting.WHITE, "/"+(isCancelable?Integer.toString(maxPacketAmount):"∞")))),
                    true);
        }
    });

    @EventHandler
    public Listener<TickEvent.InGame> tickListener = new Listener<>(event -> {
        if (getAlwaysListening()) {
            for (int i = 0; i < packetsPerClump; i++)
                if (!packets.isEmpty())
                    Objects.requireNonNull(mc.getConnection()).sendPacket(packets.poll());
                else setAlwaysListening(false);
        }
    });

    @Override
    public void onEnable() {
        if (mc.player != null) {
            assert mc.world != null;
            clonedPlayer = new RemotePlayer(mc.world, mc.getUser().getLocalGameProfile()); // Create Fake Player
            clonedPlayer.restoreFrom(mc.player);
            clonedPlayer.yHeadRot = mc.player.yHeadRot;
            mc.world.addEntity(FAKE_PLAYER_ID, clonedPlayer); //There is likely not going to be an entity with this id
        }
    }

    @Override
    public void onDisable() {
        if (packets.size() > maxPacketAmount && isCancelable && mc.player != null) {
            if (clonedPlayer != null)  // We don't want a NPE when a player tries to disable blink after logging in
                mc.player.setPos(clonedPlayer.getX(), clonedPlayer.getY(), clonedPlayer.getZ()); // Snap back to where we were
            packets.clear(); //Empty the list of packets to send
        }

        if (!gradualPacketMode) while (!packets.isEmpty()) Objects.requireNonNull(mc.getConnection()).sendPacket(packets.poll()); // Send all packets at once
        else {
            setAlwaysListening(true);
            packetsPerClump = packets.size()*(percentOfPacketsPerTick/100f); // Get the amount of packets to send
        }

        Player localPlayer = mc.player;
        if (localPlayer != null && mc.world != null) {
            mc.world.removeEntity(FAKE_PLAYER_ID); // Remove fake blink Player
            clonedPlayer = null;
        }
    }

}
