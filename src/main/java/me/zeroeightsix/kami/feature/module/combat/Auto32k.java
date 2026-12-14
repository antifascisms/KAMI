package me.zeroeightsix.kami.feature.module.combat;

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.feature.command.Command;
import me.zeroeightsix.kami.feature.module.Aura;
import me.zeroeightsix.kami.feature.module.Freecam;
import me.zeroeightsix.kami.feature.module.Module;
import me.zeroeightsix.kami.mixin.client.IMinecraftClient;
import me.zeroeightsix.kami.util.Friends;
import me.zeroeightsix.kami.util.ShulkerBoxCommon;
import me.zeroeightsix.kami.util.Viewblock;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;

@Module.Info(name = "Auto32k", category = Module.Category.COMBAT, description = "Do not use with any AntiGhostBlock Mod!")
public class Auto32k extends Module {

    private static final List<Block> blackList = Arrays.asList(
            Blocks.ENDER_CHEST,
            Blocks.CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.CRAFTING_TABLE,
            Blocks.ANVIL,
            Blocks.BREWING_STAND,
            Blocks.HOPPER,
            Blocks.DROPPER,
            Blocks.DISPENSER,
            Blocks.OAK_TRAPDOOR,
            Blocks.SPRUCE_TRAPDOOR,
            Blocks.BIRCH_TRAPDOOR,
            Blocks.JUNGLE_TRAPDOOR,
            Blocks.ACACIA_TRAPDOOR,
            Blocks.DARK_OAK_TRAPDOOR
    );

    private static final DecimalFormat df = new DecimalFormat("#.#");

    @Setting(name = "Move 32k to Hotbar")
    private boolean moveToHotbar = true;
    @Setting(name = "Auto enable Hit Aura")
    private boolean autoEnableHitAura = true;
    @Setting(name = "Place Range")
    private double placeRange = 4.0d;
    @Setting(name = "Y Offset (Hopper)")
    private int yOffset = 2;
    @Setting(name = "Place close to enemy")
    private boolean placeCloseToEnemy = false;
    @Setting(name = "Place Obi on Top")
    private boolean placeObiOnTop = true;
    @Setting(name = "Debug Messages")
    private boolean debugMessages = false;

    private int swordSlot;
    private static boolean isSneaking;

    @EventHandler
    private Listener<TickEvent.InGame> updateListener = new Listener<>(event -> {
        if (Freecam.INSTANCE.getEnabled()) {
            return;
        }

        if (!(mc.gui.screen() instanceof AbstractContainerScreen)) {
            return;
        }

        if (!moveToHotbar) {
            this.disable();
            return;
        }

        if (swordSlot == -1) {
            return;
        }

        boolean swapReady = true;

        AbstractContainerMenu container = ((AbstractContainerScreen<?>) mc.gui.screen()).getScreenHandler();

        if (container.getSlot(0).getStack().isEmpty()) {
            swapReady = false;
        }

        if (!(container.getSlot(swordSlot).getStack().isEmpty())) {
            swapReady = false;
        }

        if (swapReady) {
            assert mc.gameMode != null;
            mc.gameMode.handleInventoryMouseClick(container.containerId, 0, swordSlot - 32, ContainerInput.SWAP, mc.player);
            if (autoEnableHitAura) {
                Aura.INSTANCE.enable();
            }
            this.disable();
        }
    });

    @Override
    public void onEnable() {
        if (mc.player == null || Freecam.INSTANCE.getEnabled()) {
            this.disable();
            return;
        }

        LocalPlayer player = mc.player;

        df.setRoundingMode(RoundingMode.CEILING);

        int hopperSlot = -1;
        int shulkerSlot = -1;
        int obiSlot = -1;
        swordSlot = -1;

        for (int i = 0; i < 9; i++) {

            if (hopperSlot != -1 && shulkerSlot != -1 && obiSlot != -1) {
                break;
            }

            ItemStack stack = mc.player.inventory.getStack(i);

            if (stack == ItemStack.EMPTY || !(stack.getItem() instanceof BlockItem)) {
                continue;
            }

            Block block = ((BlockItem) stack.getItem()).getBlock();

            if (block == Blocks.HOPPER) {
                hopperSlot = i;
            } else if (ShulkerBoxCommon.isShulkerBox(stack.getItem())) {
                shulkerSlot = i;
            } else if (block == Blocks.OBSIDIAN) {
                obiSlot = i;
            }

        }

        if (hopperSlot == -1) {
            if (debugMessages) {
                Command.sendChatMessage("[Auto32k] Hopper missing, disabling.");
            }
            this.disable();
            return;
        }

        if (shulkerSlot == -1) {
            if (debugMessages) {
                Command.sendChatMessage("[Auto32k] Shulker missing, disabling.");
            }
            this.disable();
            return;
        }

        int range = (int) Math.ceil(placeRange);

        //CrystalAura crystalAura = CrystalAura.INSTANCE;
        //List<BlockPos> placeTargetList = crystalAura.getSphere(getPlayerPos(), range, range, false, true, 0);
        List<BlockPos> placeTargetList = new ArrayList<>(); // TODO

        Map<BlockPos, Double> placeTargetMap = new HashMap<>();

        BlockPos placeTarget = null;
        boolean useRangeSorting = false;

        for (BlockPos placeTargetTest : placeTargetList) {
            for (Entity entity : mc.level.entitiesForRendering()) {

                if (!(entity instanceof Player)) {
                    continue;
                }

                if (entity == mc.player) {
                    continue;
                }

                if (Friends.isFriend(entity.getName().getString())) {
                    continue;
                }

                if (yOffset != 0) {
                    if (Math.abs(mc.player.getPos().y - placeTargetTest.getY()) > Math.abs(yOffset)) {
                        continue;
                    }
                }

                if (isAreaPlaceable(placeTargetTest)) {
                    double distanceToEntity = Math.sqrt(entity.distanceToSqr(placeTargetTest.getX(), placeTargetTest.getY(), placeTargetTest.getZ()));
                    // Add distance to Map Value of placeTarget Key
                    placeTargetMap.put(placeTargetTest, placeTargetMap.containsKey(placeTargetTest) ? placeTargetMap.get(placeTargetTest) + distanceToEntity : distanceToEntity);
                    useRangeSorting = true;
                }

            }
        }

        if (placeTargetMap.size() > 0) {

            placeTargetMap.forEach((k, v) -> {
                if (!isAreaPlaceable(k)) {
                    placeTargetMap.remove(k);
                }
            });

            if (placeTargetMap.size() == 0) {
                useRangeSorting = false;
            }

        }

        if (useRangeSorting) {

            if (placeCloseToEnemy) {
                if (debugMessages) {
                    Command.sendChatMessage("[Auto32k] Placing close to Enemy");
                }
                // Get Key with lowest Value (closest to enemies)
                placeTarget = Collections.min(placeTargetMap.entrySet(), Map.Entry.comparingByValue()).getKey();
            } else {
                if (debugMessages) {
                    Command.sendChatMessage("[Auto32k] Placing far from Enemy");
                }
                // Get Key with highest Value (furthest away from enemies)
                placeTarget = Collections.max(placeTargetMap.entrySet(), Map.Entry.comparingByValue()).getKey();
            }

        } else {

            if (debugMessages) {
                Command.sendChatMessage("[Auto32k] No enemy nearby, placing at first valid position.");
            }

            // Use any place target position if no enemies are around
            for (BlockPos pos : placeTargetList) {
                if (isAreaPlaceable(pos)) {
                    placeTarget = pos;
                    break;
                }
            }

        }

        if (placeTarget == null) {
            if (debugMessages) {
                Command.sendChatMessage("[Auto32k] No valid position in range to place!");
            }
            this.disable();
            return;
        }

        if (debugMessages) {
            Command.sendChatMessage("[Auto32k] Place Target: " + placeTarget.getX() + " " + placeTarget.getY() + " " + placeTarget.getZ() + " Distance: " + df.format(mc.player.getPos().distanceTo(new Vec3(placeTarget.getX(),placeTarget.getY(),placeTarget.getZ()))));
        }

        mc.player.inventory.selectedSlot = hopperSlot;
        placeBlock(player, new BlockPos(placeTarget));

        mc.player.inventory.selectedSlot = shulkerSlot;
        placeBlock(player, new BlockPos(placeTarget.add(0, 1, 0)));

        if (placeObiOnTop && obiSlot != -1) {
            mc.player.inventory.selectedSlot = obiSlot;
            placeBlock(player, new BlockPos(placeTarget.add(0, 2, 0)));
        }

        if (isSneaking) {
            mc.player.connection.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
            isSneaking = false;
        }

        mc.player.inventory.selectedSlot = shulkerSlot;
        BlockPos hopperPos = new BlockPos(placeTarget);
        mc.player.connection.getConnection().send(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(0, 0, 0), Direction.DOWN, hopperPos, false)));
        swordSlot = shulkerSlot + 32;

    }

    private boolean isAreaPlaceable(BlockPos blockPos) {
        for (Entity entity : mc.level.getOtherEntities(null, new AABB(blockPos), EntitySelector.ENTITY_STILL_ALIVE)) {
            return false; // entity on block
        }

        if (!mc.level.getBlockState(blockPos).getMaterial().isReplaceable()) {
            return false; // no space for hopper
        }

        if (!mc.level.getBlockState(blockPos.add(0, 1, 0)).getMaterial().isReplaceable()) {
            return false; // no space for shulker
        }

        if (mc.level.getBlockState(blockPos.add(0, -1, 0)).getBlock() instanceof AirBlock) {
            return false; // air below hopper
        }

        if (mc.level.getBlockState(blockPos.add(0, -1, 0)).getBlock() instanceof LiquidBlock) {
            return false; // liquid below hopper
        }

        if (mc.player.getPos().distanceTo(new Vec3(blockPos.getX(),blockPos.getY(),blockPos.getZ())) > placeRange) {
            return false; // out of range
        }

        Block block = mc.level.getBlockState(blockPos.add(0, -1, 0)).getBlock();
        if (blackList.contains(block) || ShulkerBoxCommon.isShulkerBox(block)) {
            return false; // would need sneak
        }

        return !(mc.player.getPos().distanceTo(new Vec3(blockPos.getX(),blockPos.getY(),blockPos.getZ()).add(0, 1, 0)) > placeRange); // out of range

    }

    private static void placeBlock(LocalPlayer player, BlockPos pos) {

        if (!mc.level.getBlockState(pos).getMaterial().isReplaceable()) {
            return;
        }

        // check if we have a block adjacent to blockpos to click at
        if (!checkForNeighbours(pos)) {
            return;
        }

        for (Direction side : Direction.values()) {

            BlockPos neighbor = pos.offset(side);
            Direction side2 = side.getOpposite();

//            if (!mc.level.getBlockState(neighbor).getBlock().canCollideCheck(mc.level.getBlockState(neighbor), false)) {
//                continue;
//            }

            Vec3 hitVec = new Vec3(neighbor.getX(),neighbor.getY(),neighbor.getZ()).add(0.5, 0.5, 0.5).add(new Vec3(side2.getNormal().getX(),side2.getNormal().getY(),side2.getNormal().getZ()).multiply(0.5));

            Block neighborPos = mc.level.getBlockState(neighbor).getBlock();
            if (blackList.contains(neighborPos) || ShulkerBoxCommon.isShulkerBox(neighborPos)) {
                assert mc.player != null;
                mc.player.connection.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
                isSneaking = true;
            }

            Viewblock.faceVectorPacketInstant(player, hitVec, mc);
            mc.gameMode.useItemOn(mc.player, mc.level, InteractionHand.MAIN_HAND, new BlockHitResult(hitVec, side2, neighbor, false));
            mc.player.swing(InteractionHand.MAIN_HAND);
            ((IMinecraftClient) mc).setItemUseCooldown(4);

            return;
        }

    }

    private static boolean checkForNeighbours(BlockPos blockPos) {
        if (!hasNeighbour(blockPos)) {
            for (Direction side : Direction.values()) {
                BlockPos neighbour = blockPos.offset(side);
                if (hasNeighbour(neighbour)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    private static boolean hasNeighbour(BlockPos blockPos) {
        for (Direction side : Direction.values()) {
            BlockPos neighbour = blockPos.offset(side);
            if (!mc.level.getBlockState(neighbour).getMaterial().isReplaceable()) {
                return true;
            }
        }
        return false;
    }

}
