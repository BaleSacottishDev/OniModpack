package dev.dragonfall.kingdoms;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dragonfall Kingdoms: NPC kingdoms built from MineColonies blueprints, with territory,
 * reputation, townsfolk merchants and Recruits / Illager Invasion soldiers. Pack-only add-on.
 */
@Mod(DragonfallKingdoms.MODID)
public final class DragonfallKingdoms {
    public static final String MODID = "dragonfall_kingdoms";
    public static final Logger LOG = LoggerFactory.getLogger("DragonfallKingdoms");

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<KingdomNpc>> TOWNSFOLK = ENTITIES.register("townsfolk",
            () -> EntityType.Builder.<KingdomNpc>of(KingdomNpc::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build(MODID + ":townsfolk"));

    private static final net.neoforged.neoforge.registries.DeferredRegister.Blocks BLOCKS = net.neoforged.neoforge.registries.DeferredRegister.createBlocks(MODID);
    public static final net.neoforged.neoforge.registries.DeferredBlock<NoticeBoardBlock> NOTICE_BOARD = BLOCKS.register("notice_board",
            () -> new NoticeBoardBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .mapColor(net.minecraft.world.level.material.MapColor.WOOD).strength(-1.0F, 3600000.0F)
                    .lightLevel(s -> s.getValue(NoticeBoardBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? 11 : 0).noLootTable().noOcclusion()
                    .sound(net.minecraft.world.level.block.SoundType.WOOD)));

    public static final net.neoforged.neoforge.registries.DeferredBlock<SupplyDepotBlock> SUPPLY_DEPOT = BLOCKS.register("supply_depot",
            () -> new SupplyDepotBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .mapColor(net.minecraft.world.level.material.MapColor.WOOD).strength(2.5F)
                    .sound(net.minecraft.world.level.block.SoundType.WOOD)));
    private static final net.neoforged.neoforge.registries.DeferredRegister.Items ITEMS = net.neoforged.neoforge.registries.DeferredRegister.createItems(MODID);
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> SUPPLY_DEPOT_ITEM = ITEMS.registerSimpleBlockItem("supply_depot", SUPPLY_DEPOT);
    private static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<SupplyDepotBlockEntity>> SUPPLY_DEPOT_BE =
            BLOCK_ENTITIES.register("supply_depot", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(SupplyDepotBlockEntity::new, SUPPLY_DEPOT.get()).build(null));

    public DragonfallKingdoms(IEventBus modBus, ModContainer container) {
        ENTITIES.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        // Create funnels, chutes, hoppers and trains put items in through the item handler (kingdoms.34)
        modBus.addListener((net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) -> e.registerBlockEntity(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, SUPPLY_DEPOT_BE.get(),
                (be, side) -> new net.neoforged.neoforge.items.wrapper.InvWrapper(be.container())));
        modBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(SUPPLY_DEPOT_ITEM.get());
        });
        container.registerConfig(ModConfig.Type.SERVER, KConfig.SPEC);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(TOWNSFOLK.get(), KingdomNpc.createAttributes().build()));
        modBus.addListener(dev.dragonfall.kingdoms.net.Net::register);
        NeoForge.EVENT_BUS.register(ServerEvents.class);
    }
}
