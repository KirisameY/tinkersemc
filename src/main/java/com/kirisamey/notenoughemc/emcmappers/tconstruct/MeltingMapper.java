package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import com.mojang.logging.LogUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.melting.MeltingRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EMCMapper(requiredMods = {"tconstruct"})
public class MeltingMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

    private static final TagKey<Item> HEADS_TAG_0 = TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:heads"));
    private static final TagKey<Item> HEADS_TAG_1 = TagKey.create(Registries.ITEM, ResourceLocation.parse("minecraft:noteblock_top_instruments"));

    private static final TagKey<Item> TRIM_MATS_TAG = TagKey.create(Registries.ITEM, ResourceLocation.parse("minecraft:trim_materials"));
    private static final TagKey<Item> INGOTS_TAG = TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:ingots"));


    @Override public String getName() {
        return "tinkers' melting mapper";
    }

    @Override public String getDescription() {
        return "";
    }

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> iMappingCollector,
                            CommentedFileConfig commentedFileConfig, ReloadableServerResources reloadableServerResources,
                            RegistryAccess registryAccess, ResourceManager resourceManager) {
        var collector = EMCMapperUtils.getCollector(iMappingCollector);
        if (collector == null) return;

        var recipeManager = reloadableServerResources.getRecipeManager();
        var recipes = RecipeHelper.getRecipes(recipeManager, TinkerRecipeTypes.MELTING.get(), MeltingRecipe.class);

        //todo: only add these below:
        // minecraft:trim_materials
        // forge:ingots


        // too many recipes for the same liquid contaminate EMC calculations due to loss of precision
        // so if possible, try to retain only the most fundamental one.
        @Getter
        @RequiredArgsConstructor
        class SingleMaterialRecipe {
            private final int outAmount;
            private final NormalizedSimpleStack inputType;
            private final int inputCount;
        }

        @Getter
        @RequiredArgsConstructor
        class MaterialRecipes {
            private final NormalizedSimpleStack outType;
            private final List<SingleMaterialRecipe> inputs = new ArrayList<>();
            @Setter
            private boolean locked = false;
        }

        Map<NormalizedSimpleStack, MaterialRecipes> finalRecipes = new HashMap<>();

        for (var recipe : recipes) {
            var out = NSSFluid.createFluid(recipe.getOutput());
            var amount = recipe.getOutput().getAmount();

            for (var inputStack : recipe.getInput().getItems()) {

                if (inputStack.is(HEADS_TAG_0)) {
                    LogUtils.getLogger().atInfo().log("fuck the recipe of skulls");
                    continue;
                }
                if (inputStack.is(HEADS_TAG_1)) {
                    LogUtils.getLogger().atInfo().log("WHY THE FUCK");
                    continue;
                }


                var r = finalRecipes.get(out);
                if (r == null) {
                    r = new MaterialRecipes(out);
                    finalRecipes.put(out, r);
                }

                // if already found bars, skip
                if (r.isLocked()) continue;

                if (inputStack.is(TRIM_MATS_TAG) || inputStack.is(INGOTS_TAG)) {
                    r.setLocked(true);
                    r.getInputs().clear();
                }

                var inputType = NSSItem.createItem(inputStack);
                var inputCount = inputStack.getCount();
                r.getInputs().add(new SingleMaterialRecipe(amount, inputType, inputCount));
            }
        }

        var debugLogger = LogUtils.getLogger().atDebug();
        finalRecipes.values().forEach(matRecipes -> matRecipes.getInputs().forEach(recipe -> {
            // Java's stupid API forced me to do it this way
            // Map<NormalizedSimpleStack, Integer> input = Map.of(recipe.getInputType(), recipe.getInputCount());
            Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
            input.put(recipe.getInputType(), recipe.getInputCount());

            debugLogger.log("out:" + matRecipes.getOutType() + ", amount:" + recipe.outAmount + ", input:" + input);
            collector.addConversion(recipe.outAmount, matRecipes.outType, input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
        }));
    }
}
