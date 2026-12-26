package com.estructura;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("estructura")
public class EstructuraMod {
    private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(ForgeRegistries.BLOCKS, "estructura");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "estructura");

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion();
    }

    private static final RegistryObject<Block> ARMAZON = BLOQUES.register("armazon", () -> new ArmazonBlock(metal()));
    private static final RegistryObject<Block> MEDIO = BLOQUES.register("medio_soporte", () -> new SlabBlock(metal()));
    private static final RegistryObject<Item> ARMAZON_ITEM = ITEMS.register("armazon",
            () -> new BlockItem(ARMAZON.get(), new Item.Properties()));
    private static final RegistryObject<Item> MEDIO_ITEM = ITEMS.register("medio_soporte",
            () -> new BlockItem(MEDIO.get(), new Item.Properties()));

    public EstructuraMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOQUES.register(bus);
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
                e.accept(ARMAZON_ITEM.get());
                e.accept(MEDIO_ITEM.get());
            }
        });
    }
}
