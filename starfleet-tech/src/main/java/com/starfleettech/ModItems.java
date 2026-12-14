package com.starfleettech;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, StarfleetTech.MOD_ID);

    public static final RegistryObject<Item> TRICORDER =
            ITEMS.register("tricorder", () -> new TricorderItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PHASER =
            ITEMS.register("phaser", () -> new PhaserItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> PDA =
            ITEMS.register("pda", () -> new PdaItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DILITHIUM_CRYSTAL =
            ITEMS.register("dilithium_crystal", () -> new Item(new Item.Properties()));

    // Dive gear.
    public static final RegistryObject<Item> REBREATHER = ITEMS.register("rebreather",
            () -> new ArmorItem(ModArmorMaterials.DIVE, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_TANK = ITEMS.register("oxygen_tank",
            () -> new ArmorItem(ModArmorMaterials.DIVE, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> FINS = ITEMS.register("fins",
            () -> new ArmorItem(ModArmorMaterials.DIVE, ArmorItem.Type.BOOTS, new Item.Properties()));
    public static final RegistryObject<Item> DEPTH_GAUGE = ITEMS.register("depth_gauge",
            () -> new DepthGaugeItem(new Item.Properties().stacksTo(1)));

    // Environmental Suit.
    public static final RegistryObject<Item> EVA_HELMET = ITEMS.register("eva_helmet",
            () -> new ArmorItem(ModArmorMaterials.EVA, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> EVA_SUIT = ITEMS.register("eva_suit",
            () -> new ArmorItem(ModArmorMaterials.EVA, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> EVA_LEGGINGS = ITEMS.register("eva_leggings",
            () -> new ArmorItem(ModArmorMaterials.EVA, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> EVA_BOOTS = ITEMS.register("eva_boots",
            () -> new ArmorItem(ModArmorMaterials.EVA, ArmorItem.Type.BOOTS, new Item.Properties()));
}
