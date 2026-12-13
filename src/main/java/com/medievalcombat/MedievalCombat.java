package com.medievalcombat;

import com.medievalcombat.network.CombatNetwork;
import com.medievalcombat.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MedievalCombat.MOD_ID)
public final class MedievalCombat {
    public static final String MOD_ID = "medievalcombat";

    public MedievalCombat() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        modEventBus.addListener(this::addCreative);
        CombatNetwork.register();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.LONGSWORD.get());
            event.accept(ModItems.WARHAMMER.get());
            event.accept(ModItems.BATTLEAXE.get());
            event.accept(ModItems.MACE.get());
            event.accept(ModItems.SPEAR.get());
            event.accept(ModItems.DAGGER.get());
            event.accept(ModItems.LONGBOW.get());
            event.accept(ModItems.CROSSBOW.get());
            event.accept(ModItems.BANDAGE.get());
            event.accept(ModItems.SPLINT.get());
        }
    }
}
