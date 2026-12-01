package net.vg.extrachests.fabric.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.vg.extrachests.registry.ModChestBoatRegistries;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.registry.ModMinecartRegistries;
import net.vg.extrachests.util.WoodType;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {

    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
        return new RecipeProvider(provider, recipeOutput) {
            @Override
            public void buildRecipes() {
                generateChestRecipes();
                generateChestBoatRecipes();
                generateChestMinecartRecipes();
                generateChestIngredientRecipes();
            }
            
            private void generateChestRecipes() {
                // Generate recipes for all implemented wood types
                ModChestRegistries.chestBlocks().forEach((wood, block) -> {
                    shaped(RecipeCategory.DECORATIONS, block.get())
                            .pattern("###")
                            .pattern("# #")
                            .pattern("###")
                            .define('#', getPlanksForWoodType(wood))
                            .group("chest")
                            .unlockedBy("has_planks", has(getPlanksForWoodType(wood)))
                            .save(output);
                });
                ModChestRegistries.trappedBlocks().forEach((wood, block) -> {
                    // Trapped chest recipe (chest + tripwire hook)
                    shapeless(RecipeCategory.REDSTONE, block.get())
                            .requires(ModChestRegistries.chestBlocks().get(wood).get())
                            .requires(Items.TRIPWIRE_HOOK)
                            .group("chest")
                            .unlockedBy("has_chest", has(ModChestRegistries.chestBlocks().get(wood).get()))
                            .save(output);
                });
            }

            /** Vanilla recipes that take a plain chest, accepting any of this mod's chests instead. */
            private void generateChestIngredientRecipes() {
                var chests = ModItemTagProvider.MOD_WOODEN_CHESTS;
                shaped(RecipeCategory.REDSTONE, Items.HOPPER)
                        .define('C', chests).define('I', Items.IRON_INGOT)
                        .pattern("I I").pattern("ICI").pattern(" I ")
                        .group("hopper")
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(output, "extrachests:hopper_from_wooden_chest");
                shaped(RecipeCategory.MISC, Items.SHULKER_BOX)
                        .define('#', chests).define('-', Items.SHULKER_SHELL)
                        .pattern("-").pattern("#").pattern("-")
                        .group("shulker_box")
                        .unlockedBy("has_shulker_shell", has(Items.SHULKER_SHELL))
                        .save(output, "extrachests:shulker_box_from_wooden_chest");
                shaped(RecipeCategory.MISC, net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.vg.extrachests.util.Identifier.of("minecraft", "copper_chest")))
                        .define('#', Items.COPPER_INGOT).define('X', chests)
                        .pattern("###").pattern("#X#").pattern("###")
                        .group("copper_chest")
                        .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                        .save(output, "extrachests:copper_chest_from_wooden_chest");
            }

            public void generateChestBoatRecipes() {
                ModChestBoatRegistries.items().forEach((key, itemSup) -> {
                    var boatItem = ModChestBoatRegistries.vanillaBoatItem(key.boatWood);

                    Item chestItem;
                    if (key.ender) {
                        chestItem = Items.ENDER_CHEST;
                    } else {
                        // look up the chest block *safely*
                        var chestSup = ModChestRegistries.chestBlocks().get(key.chestWood);
                        if (chestSup == null) return; // skip combos without a chest block registered
                        chestItem = chestSup.get().asItem();
                    }

                    shapeless(RecipeCategory.TRANSPORTATION, itemSup.get())
                            .requires(boatItem)
                            .requires(chestItem)
                            .group("chest_boat")
                            .unlockedBy("has_boat", has(boatItem))
                            .save(output);
                });
            }

            public void generateChestMinecartRecipes() {
                ModMinecartRegistries.items().forEach((id, itemSup) -> {
                    Item chestItem = id.equals(ModMinecartRegistries.ENDER_ID)
                            ? Items.ENDER_CHEST
                            : ModChestRegistries.chestBlocks().get(chestWood(id)).get().asItem();
                    shapeless(RecipeCategory.TRANSPORTATION, itemSup.get())
                            .requires(Items.MINECART)
                            .requires(chestItem)
                            .group("chest_minecart")
                            .unlockedBy("has_minecart", has(Items.MINECART))
                            .save(output);
                });
            }

            private WoodType chestWood(String minecartId) {
                return ModMinecartRegistries.chestEntities().keySet().stream()
                        .filter(wood -> ModMinecartRegistries.idPath(wood).equals(minecartId))
                        .findFirst().orElseThrow();
            }

            private Item getPlanksForWoodType(WoodType woodType) {
                return switch (woodType) {
                    case OAK -> Items.OAK_PLANKS;
                    case BIRCH -> Items.BIRCH_PLANKS;
                    case SPRUCE -> Items.SPRUCE_PLANKS;
                    case JUNGLE -> Items.JUNGLE_PLANKS;
                    case ACACIA -> Items.ACACIA_PLANKS;
                    case DARK_OAK -> Items.DARK_OAK_PLANKS;
                    case MANGROVE -> Items.MANGROVE_PLANKS;
                    case CHERRY -> Items.CHERRY_PLANKS;
                    case PALE_OAK -> Items.PALE_OAK_PLANKS;
                    case BAMBOO -> Items.BAMBOO_PLANKS;
                    case CRIMSON -> Items.CRIMSON_PLANKS;
                    case WARPED -> Items.WARPED_PLANKS;
                };
            }
        };
    }

    @Override
    public String getName() {
        return "";
    }
}
