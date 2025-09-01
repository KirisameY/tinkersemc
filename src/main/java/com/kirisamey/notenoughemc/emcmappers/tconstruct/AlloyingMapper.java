package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import com.mojang.logging.LogUtils;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.alloying.AlloyRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@EMCMapper(requiredMods = "tconstruct")
public class AlloyingMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

    @Override public String getName() {
        return "tinkers' alloying mapper";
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
        var recipes = RecipeHelper.getRecipes(recipeManager, TinkerRecipeTypes.ALLOYING.get(), AlloyRecipe.class);

        var debugLogger = LogUtils.getLogger().atDebug();
        for (var recipe : recipes) {
            var out = recipe.getOutput();
            var outStack = NSSFluid.createFluid(out);
            var amount = out.getAmount();
            var ingredients = recipe.getInputs();

            List<List<FluidStack>> inputs = List.of(List.of());
            for (var ingredient : ingredients) {
                if (ingredient.catalyst()) continue;
                var tempInputs = inputs;
                inputs = ingredient.fluid().getFluids().stream().flatMap(f -> tempInputs.stream().map(i -> {
                    var input = new ArrayList<>(i);
                    input.add(f);
                    return (List<FluidStack>) input;
                })).toList();
            }

            inputs.stream().map(i -> i.stream().collect(Collectors.toMap(
                    f -> (NormalizedSimpleStack) NSSFluid.createFluid(f),
                    FluidStack::getAmount,
                    Integer::sum
            ))).forEach(input -> {
                debugLogger.log("out:" + outStack + ", amount:" + amount + ", input:" + input);
                collector.addConversion(amount, outStack, input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
            });
        }
    }
}
