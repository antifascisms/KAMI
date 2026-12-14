package me.zeroeightsix.kami.target

import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.contains
import me.zeroeightsix.kami.event.TickEvent.InGame
import me.zeroeightsix.kami.isFriend
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.ResettableLazy
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BonemealableBlock
import net.minecraft.world.level.block.NetherPortalBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.SimpleWaterloggedBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.entity.EnderChestBlockEntity
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.ambient.AmbientCreature
import net.minecraft.world.entity.NeutralMob
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.animal.fish.WaterAnimal
import net.minecraft.world.entity.animal.golem.IronGolem
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.animal.wolf.Wolf
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart
import net.minecraft.world.Container
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.tags.ItemTags
import net.minecraft.tags.BlockItemTags
import net.minecraft.tags.TagKey
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.ChunkPos
private fun isPassive(e: Entity): Boolean {
    if (e is Enemy || (e is Wolf && e.persistentAngerTarget?.uuid != mc.player?.uuid)) return false
    return if (e is AgeableMob || e is AmbientCreature || e is WaterAnimal) true else e is IronGolem && e.target === null
}

private fun isHostile(e: Entity) = e is Enemy || (e is NeutralMob && e.persistentAngerTarget?.uuid == mc.player?.uuid)

private operator fun <T> ((T) -> Boolean).not() = { t: T -> !this(t) }

private val allEntities
    get() = mc.level?.entitiesForRendering()
private val allPlayers
    get() = mc.level?.players()

/** All block entities in loaded chunks within render distance of the player. */
internal val allBlockEntities: List<BlockEntity>?
    get() {
        val level = mc.level ?: return null
        val player = mc.player ?: return null
        val centre = ChunkPos.containing(player.blockPosition())
        val radius = mc.options.effectiveRenderDistance
        val list = ArrayList<BlockEntity>()
        for (x in centre.x - radius..centre.x + radius) {
            for (z in centre.z - radius..centre.z + radius) {
                level.chunkSource.getChunkNow(x, z)?.let { list.addAll(it.blockEntities.values) }
            }
        }
        return list
    }

private val ORE_TAGS = listOf(
    BlockItemTags.COAL_ORES, BlockItemTags.IRON_ORES, BlockItemTags.COPPER_ORES, BlockItemTags.GOLD_ORES,
    BlockItemTags.REDSTONE_ORES, BlockItemTags.LAPIS_ORES, BlockItemTags.DIAMOND_ORES, BlockItemTags.EMERALD_ORES
)
private val NETHER_ORES = setOf(net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE, net.minecraft.world.level.block.Blocks.NETHER_QUARTZ_ORE, net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS)

private fun isOre(block: Block) =
    block in NETHER_ORES || ORE_TAGS.any { block.defaultBlockState().`is`(it.block()) }

private fun Item.inTag(tag: TagKey<Item>) = builtInRegistryHolder().`is`(tag)
private fun Item.has(component: net.minecraft.core.component.DataComponentType<*>) = components().has(component)
private val Item.path get() = BuiltInRegistries.ITEM.getKey(this).path

internal fun <T> emptyIterator() = emptyList<T>().iterator()

interface CategorisedTargetProvider<T> {
    val provider: ResettableLazy<List<T>?>
    val belongsFunc: (T) -> Boolean

    fun invalidate() = provider.invalidate()
    fun iterator() = provider.value
}

@Suppress("unused")
enum class EntityCategory(
    val _belongsFunc: (Entity) -> Boolean,
    internal val baseIterable: () -> Iterable<Entity>?,
    /**
     * Player targets work on the pre-filtered set of players minecraft provides.
     * That means their `belongsFunc` will produce false positives when tested against non-player entities.
     * This method is used to identify whether or not an entity belongs to the base collection the target uses.
     */
    internal val genericBaseBelongsFunc: (Entity) -> Boolean = { true }
) : CategorisedTargetProvider<Entity> {
    NONE({ false }, ::emptyList, { false }),
    LIVING({ it is LivingEntity }, ::allEntities),
    NOT_LIVING({ it !is LivingEntity }, ::allEntities),
    PASSIVE(::isPassive, LIVING::iterator),
    HOSTILE(::isHostile, LIVING::iterator),
    ALL_PLAYERS({ true }, ::allPlayers, { it is Player }),
    FRIENDLY_PLAYERS({ (it as Player).isFriend() }, ALL_PLAYERS::iterator, ALL_PLAYERS.genericBaseBelongsFunc),
    NONFRIENDLY_PLAYERS(
        { !(it as Player).isFriend() },
        ALL_PLAYERS::iterator,
        ALL_PLAYERS.genericBaseBelongsFunc
    ),
    DROPPED_ITEMS({ it is ItemEntity }, ::allEntities),
    MINECARTS({ it is AbstractMinecart }, ::allEntities),
    ITEM_FRAMES({ it is ItemFrame }, ::allEntities);

    override val belongsFunc: (Entity) -> Boolean = { this.genericBaseBelongsFunc(it) && this._belongsFunc(it) }

    override val provider = ResettableLazy {
        this.baseIterable()?.filter(this._belongsFunc)
    }
}

@Suppress("unused")
enum class BlockEntityCategory(
    override val belongsFunc: (BlockEntity) -> Boolean,
    internal val baseCollection: () -> List<BlockEntity>?
) : CategorisedTargetProvider<BlockEntity> {
    NONE({ false }, ::emptyList),
    ALL_BLOCK_ENTITIES({ true }, ::allBlockEntities),
    CONTAINERS({ it is Container }, ::allBlockEntities),
    CHESTS({ it is ChestBlockEntity }, ::allBlockEntities),
    ENDER_CHESTS({ it is EnderChestBlockEntity }, ::allBlockEntities),
    SHULKERS({ it is ShulkerBoxBlockEntity }, CONTAINERS::iterator);

    override val provider = ResettableLazy {
        this.baseCollection()?.filter(belongsFunc)
    }
}

@Suppress("unused")
enum class BlockCategory(override val belongsFunc: (Block) -> Boolean) : CategorisedTargetProvider<Block> {
    NONE({ false }),
    ORES(::isOre),
    NETHER_PORTAL({ it is NetherPortalBlock }),
    SLABS({ it is SlabBlock }),
    FERTILIZABLE({ it is BonemealableBlock }),
    WATERLOGGABLE({ it is SimpleWaterloggedBlock });

    override val provider: ResettableLazy<List<Block>?> = ResettableLazy { emptyList() }
}

@Suppress("unused")
enum class ItemCategory(override val belongsFunc: (Item) -> Boolean) : CategorisedTargetProvider<Item> {
    // sorted by priority
    NONE({ false }),
    GRIEFING_TOOLS({ it in griefingTools }),

    AXES({ it.inTag(ItemTags.AXES) }),
    SHOVELS({ it.inTag(ItemTags.SHOVELS) }),
    PICKAXES({ it.inTag(ItemTags.PICKAXES) }),
    SWORDS({ it.inTag(ItemTags.SWORDS) }),
    HOES({ it.inTag(ItemTags.HOES) }),
    TOOLS({ it.has(DataComponents.TOOL) || it.has(DataComponents.WEAPON) || it in additionalTools }),

    WEARABLE({ it.has(DataComponents.EQUIPPABLE) }),

    FOOD({ it.has(DataComponents.FOOD) || it == Items.CAKE }),
    ROTTEN_FOOD({ it in rottenFood }),
    NON_ROTTEN_FOOD({ it.has(DataComponents.FOOD) && it !in rottenFood }),

    REDSTONE({ it in additionalRedstone || redstoneKeywords.any { k -> it.path.contains(k) } }),
    RESOURCES({ it in resources }),
    MOB_DROPS({ it in mobDrops }),
    ORES({ ((it as? BlockItem)?.block?.let(::isOre) ?: false) }),
    WOOD({ woodTags.any { t -> it.inTag(t) } || it in additionalWood || it.inTag(ItemTags.SAPLINGS) }),

    BLOCKS({ it is BlockItem });

    companion object {
        private val griefingTools = setOf(
            Items.TNT,
            Items.TNT_MINECART,
            Items.FLINT,
            Items.FLINT_AND_STEEL,
            Items.GUNPOWDER,
            Items.SAND,
            Items.LAVA_BUCKET,
            Items.WATER_BUCKET,
            Items.END_CRYSTAL
        )

        private val additionalTools = setOf(
            Items.SHEARS,
            Items.FISHING_ROD,
            Items.FLINT_AND_STEEL
        )

        private val additionalRedstone = setOf(
            Items.SLIME_BLOCK,
            Items.HONEY_BLOCK,
            Items.REDSTONE_ORE, // this is here since redstone ore can detect updates to some extend and thus is usable in contraptions
            Items.ACTIVATOR_RAIL,
            Items.DETECTOR_RAIL,
            Items.POWERED_RAIL,
            Items.TNT_MINECART
        )

        private val resources = setOf(
            // normal
            Items.IRON_INGOT,
            Items.GOLD_INGOT,
            Items.NETHERITE_INGOT,
            Items.DIAMOND,
            Items.REDSTONE,
            Items.COAL,
            Items.CHARCOAL,
            Items.NETHERITE_SCRAP,
            Items.LAPIS_LAZULI,

            // blocks
            Items.IRON_BLOCK,
            Items.GOLD_BLOCK,
            Items.NETHERITE_BLOCK,
            Items.DIAMOND_BLOCK,
            Items.REDSTONE_BLOCK,
            Items.COAL_BLOCK,
            // Items.CHARCOAL_BLOCK, oh wait that doesnt exist
            Items.LAPIS_BLOCK,

            // nuggets
            Items.IRON_NUGGET,
            Items.GOLD_NUGGET,
            // Items.NETHERITE_NUGGET, oh wait that doesnt exist either
        )

        private val mobDrops = setOf(
            Items.ROTTEN_FLESH,
            Items.GUNPOWDER,
            Items.BONE,
            Items.STRING,
            Items.SPIDER_EYE,
            Items.BLAZE_ROD,
            Items.SLIME_BALL,
            Items.SHULKER_SHELL,
            Items.ARROW,
            Items.BOW,
            Items.CROSSBOW,
            Items.ENDER_PEARL,
            Items.GOLD_NUGGET,
            Items.MAGMA_CREAM,

            Items.CHICKEN,
            Items.BEEF,
            Items.PORKCHOP,
            Items.MUTTON,
            Items.SALMON,
            Items.RABBIT,
            Items.COD,
            Items.TROPICAL_FISH,

            // these are dropped by witches
            Items.GLASS_BOTTLE,
            Items.REDSTONE,
            Items.GLOWSTONE_DUST
        )

        private val additionalWood = setOf(
            Items.WARPED_FUNGUS,
            Items.CRIMSON_FUNGUS,
            Items.STICK
        )

        private val woodTags = listOf(
            ItemTags.LOGS, ItemTags.PLANKS, ItemTags.WOODEN_SLABS, ItemTags.WOODEN_STAIRS, ItemTags.WOODEN_FENCES,
            ItemTags.WOODEN_DOORS, ItemTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_BUTTONS, ItemTags.WOODEN_PRESSURE_PLATES
        )

        // Foods that give a harmful effect when eaten
        private val rottenFood = setOf(
            Items.ROTTEN_FLESH,
            Items.SPIDER_EYE,
            Items.POISONOUS_POTATO,
            Items.PUFFERFISH,
            Items.CHICKEN,
            Items.SUSPICIOUS_STEW
        )

        // Replaces the removed "redstone" creative tab check
        private val redstoneKeywords = listOf(
            "redstone", "piston", "repeater", "comparator", "observer", "hopper", "dropper", "dispenser", "lever",
            "button", "pressure_plate", "tripwire", "daylight_detector", "target", "lectern", "note_block",
            "sculk_sensor", "rail", "trapped_chest", "crafter", "copper_bulb"
        )
    }

    override val provider: ResettableLazy<List<Item>?> = ResettableLazy { emptyList() }
}

@Suppress("unused")
val invalidationListener = Listener<InGame>({
    EntityCategory.values().forEach(CategorisedTargetProvider<*>::invalidate)
    BlockEntityCategory.values().forEach(CategorisedTargetProvider<*>::invalidate)
}).also {
    KamiMod.EVENT_BUS.subscribe(it)
}
