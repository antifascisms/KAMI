package me.zeroeightsix.kami.target

import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.contains
import me.zeroeightsix.kami.event.TickEvent.InGame
import me.zeroeightsix.kami.isFriend
import me.zeroeightsix.kami.itemPredicate
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.ResettableLazy
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.BonemealableBlock
import net.minecraft.world.level.material.Material
import net.minecraft.world.level.block.NetherPortalBlock
import net.minecraft.world.level.block.OreBlock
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
import net.minecraft.world.item.AxeItem
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.HoeItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Items
import net.minecraft.world.item.PickaxeItem
import net.minecraft.world.item.ShovelItem
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.TieredItem
import net.minecraft.world.item.Wearable
import net.minecraft.tags.ItemTags
private fun isPassive(e: Entity): Boolean {
    if (e is Enemy || (e is Wolf && e.persistentAngerTarget != mc.player?.uUID)) return false
    return if (e is AgeableMob || e is AmbientCreature || e is WaterAnimal) true else e is IronGolem && e.target === null
}

private fun isHostile(e: Entity) = e is Enemy || (e is NeutralMob && e.persistentAngerTarget == mc.player?.uUID)

private operator fun <T> ((T) -> Boolean).not() = { t: T -> !this(t) }

private val allEntities
    get() = mc.world?.entitiesForRendering()
private val allPlayers
    get() = mc.world?.players

private val allBlockEntities
    get() = mc.world?.blockEntityList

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
    ORES({ it is OreBlock }),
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

    AXES({ it is AxeItem }),
    SHOVELS({ it is ShovelItem }),
    PICKAXES({ it is PickaxeItem }),
    SWORDS({ it is SwordItem }),
    HOES({ it is HoeItem }),
    TOOLS({ it is TieredItem || it in additionalTools }),

    WEARABLE({ it is Wearable || (it as? BlockItem)?.block is Wearable }),

    FOOD({ it.isEdible || it == Items.CAKE }),
    ROTTEN_FOOD({ food ->
        food.foodProperties?.activeEffects?.betweenClosedStream()
            ?.anyMatch { effect -> !effect.first.effectType.isBeneficial }
            ?: false
    }),
    NON_ROTTEN_FOOD({ food ->
        food.foodProperties?.activeEffects?.betweenClosedStream()
            ?.allMatch { effect -> effect.first.effectType.isBeneficial }
            ?: false
    }),

    REDSTONE({ it.group == CreativeModeTab.REDSTONE || it in additionalRedstone }),
    RESOURCES({ it in resources }),
    MOB_DROPS({ it in mobDrops }),
    ORES({ (it as? BlockItem)?.block is OreBlock || it == Items.ANCIENT_DEBRIS }),
    WOOD({ (it as? BlockItem)?.block?.defaultBlockState()?.material in woodMaterials || it in additionalWood }),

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
            itemPredicate { item(Items.WARPED_FUNGUS) },
            itemPredicate { item(Items.CRIMSON_FUNGUS) },
            itemPredicate { item(Items.STICK) },
            itemPredicate { tag(ItemTags.SAPLINGS) }
        )

        private val woodMaterials = setOf(
            Material.WOOD,
            Material.NETHER_WOOD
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