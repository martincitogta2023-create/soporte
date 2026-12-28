package com.soporte;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("soporte")
public class SoporteMod {
    private static final DeferredRegister<Block> BLOQUES = DeferredRegister.create(ForgeRegistries.BLOCKS, "soporte");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "soporte");
    private static final List<RegistryObject<Item>> TODOS = new ArrayList<>();

    static {
        registrar("soporte_negro", () -> new SoporteBlock(metal().dynamicShape()));
        registrar("cama", () -> new CamaBlock(metal()));
        registrar("armazon", () -> new ArmazonBlock(metal(), false));
        registrar("armazon_alto", () -> new ArmazonBlock(metal(), true));
        registrar("cruz", () -> new PiezaBlock(metal(), false));
        registrar("escalera", () -> new PiezaBlock(metal(), true));
    }

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion();
    }

    private static void registrar(String nombre, Supplier<Block> bloque) {
        RegistryObject<Block> b = BLOQUES.register(nombre, bloque);
        TODOS.add(ITEMS.register(nombre, () -> new BlockItem(b.get(), new Item.Properties())));
    }

    public SoporteMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOQUES.register(bus);
        ITEMS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) TODOS.forEach(i -> e.accept(i.get()));
        });
    }
}
