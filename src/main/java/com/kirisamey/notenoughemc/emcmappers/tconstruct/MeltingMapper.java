package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSFluid;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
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
        var recipeManager = reloadableServerResources.getRecipeManager();
        var recipes = RecipeHelper.getRecipes(recipeManager, TinkerRecipeTypes.MELTING.get(), MeltingRecipe.class);

        for (var recipe : recipes) {
            var out = recipe.getOutput();
            var amount = out.getAmount();

            for (var inputStack : recipe.getInput().getItems()) {
//                Map<NormalizedSimpleStack, Integer> input = Map.of(NSSItem.createItem(inputStack), inputStack.getCount());
                Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
                input.put(NSSItem.createItem(inputStack), inputStack.getCount());

                iMappingCollector.addConversion(amount, NSSFluid.createFluid(out), input);
            }
        }
    }
}
