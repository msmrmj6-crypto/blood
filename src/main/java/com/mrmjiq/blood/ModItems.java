package com.mrmjiq.blood;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import java.util.function.Function;

public final class ModItems {

    /** Blood Blade material: a bit sturdier and harder-hitting than iron. */
    public static final ToolMaterial BLOOD_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            500,   // durability
            6.0F,  // mining speed
            3.0F,  // attack damage bonus
            14,    // enchantability
            ItemTags.IRON_TOOL_MATERIALS
    );

    public static final Item BLOOD = register("blood", Item::new, new Item.Properties());

    public static final Item BLOOD_BLADE = register(
            "blood_blade",
            BloodBladeItem::new,
            new Item.Properties().sword(BLOOD_MATERIAL, 3.0F, -2.4F)
    );

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(BloodMod.MOD_ID, name)
        );
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> entries.accept(BLOOD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> entries.accept(BLOOD_BLADE));
    }

    private ModItems() {}
}
