package com.yukimod;

import com.yukimod.entity.YukiEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class YukiMod implements ModInitializer {
    public static final String MODID = "yukimod";

    public static final EntityType<YukiEntity> YUKI = Registry.register(
            Registries.ENTITY_TYPE, new Identifier(MODID, "yuki"),
            FabricEntityTypeBuilder.create(SpawnGroup.CREATURE, YukiEntity::new)
                    .dimensions(EntityDimensions.fixed(0.6f, 1.8f))
                    .trackRangeBlocks(64).build());

    public static final Item WARDROBE = new Item(new FabricItemSettings().maxCount(1));
    public static final Item LEGWEAR_BOX = new Item(new FabricItemSettings().maxCount(1));
    public static final Item YUKI_SPAWN_EGG = new SpawnEggItem(YUKI, 0xF4FAFF, 0x8EC9F0, new FabricItemSettings());

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(YUKI, YukiEntity.createAttributes());
        Registry.register(Registries.ITEM, new Identifier(MODID, "wardrobe"), WARDROBE);
        Registry.register(Registries.ITEM, new Identifier(MODID, "legwear_box"), LEGWEAR_BOX);
        Registry.register(Registries.ITEM, new Identifier(MODID, "yuki_spawn_egg"), YUKI_SPAWN_EGG);
        Registry.register(Registries.ITEM_GROUP, new Identifier(MODID, "main"),
                FabricItemGroup.builder()
                        .icon(() -> new ItemStack(WARDROBE))
                        .displayName(Text.translatable("itemGroup.yukimod"))
                        .entries((ctx, entries) -> {
                            entries.add(YUKI_SPAWN_EGG);
                            entries.add(WARDROBE);
                            entries.add(LEGWEAR_BOX);
                        }).build());
    }
}
