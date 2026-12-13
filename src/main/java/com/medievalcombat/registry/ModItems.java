package com.medievalcombat.registry;

import com.medievalcombat.MedievalCombat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registered items belonging to Medieval Combat. */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MedievalCombat.MOD_ID);

    public static final RegistryObject<Item> LONGSWORD = ITEMS.register(
            "longsword",
            () -> new SwordItem(Tiers.IRON, 3, -2.6F, new Item.Properties())
    );

    public static final RegistryObject<Item> WARHAMMER = ITEMS.register(
            "warhammer",
            () -> new SwordItem(Tiers.IRON, 5, -3.2F, new Item.Properties())
    );

    public static final RegistryObject<Item> BATTLEAXE = ITEMS.register(
            "battleaxe",
            () -> new SwordItem(Tiers.IRON, 6, -3.3F, new Item.Properties())
    );

    public static final RegistryObject<Item> MACE = ITEMS.register(
            "mace",
            () -> new SwordItem(Tiers.IRON, 6, -3.4F, new Item.Properties())
    );

    public static final RegistryObject<Item> SPEAR = ITEMS.register(
            "spear",
            () -> new SwordItem(Tiers.IRON, 2, -2.4F, new Item.Properties())
    );

    public static final RegistryObject<Item> DAGGER = ITEMS.register(
            "dagger",
            () -> new SwordItem(Tiers.IRON, 1, -1.5F, new Item.Properties())
    );

    public static final RegistryObject<Item> LONGBOW = ITEMS.register(
            "longbow",
            () -> new BowItem(new Item.Properties().durability(720))
    );

    public static final RegistryObject<Item> CROSSBOW = ITEMS.register(
            "crossbow",
            () -> new CrossbowItem(new Item.Properties().durability(465))
    );

    public static final RegistryObject<Item> BANDAGE = ITEMS.register(
            "bandage",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPLINT = ITEMS.register(
            "splint",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
