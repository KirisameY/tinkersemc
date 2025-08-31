package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import com.mojang.logging.LogUtils;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.arithmetic.IValueArithmetic;
import moze_intel.projecte.api.mapper.collector.IExtendedMappingCollector;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import moze_intel.projecte.emc.arithmetic.FullBigFractionArithmetic;
import moze_intel.projecte.shaded.org.apache.commons.math3.fraction.BigFraction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraftforge.common.Tags;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.melting.MeltingRecipe;

import java.util.HashMap;
import java.util.Map;

@EMCMapper(requiredMods = {"tconstruct"})
public class MeltingMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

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

        for (var recipe : recipes) {
            var out = recipe.getOutput();
            var amount = out.getAmount();

            for (var inputStack : recipe.getInput().getItems()) {
                var headsTag = TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:heads"));
                var headsTag1 = TagKey.create(Registries.ITEM, ResourceLocation.parse("minecraft:noteblock_top_instruments"));
                if (inputStack.is(headsTag)) {
                    LogUtils.getLogger().atInfo().log("fuck the recipe of skulls");
                    continue;
                }
                if (inputStack.is(headsTag1)) {
                    LogUtils.getLogger().atInfo().log("WHY THE FUCK");
                    continue;
                }
                // Java's stupid API forced me to do it this way
                // Map<NormalizedSimpleStack, Integer> input = Map.of(NSSItem.createItem(inputStack), inputStack.getCount());
                Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
                input.put(NSSItem.createItem(inputStack), inputStack.getCount());

                collector.addConversion(amount, NSSFluid.createFluid(out), input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
            }
        }
    }
}
