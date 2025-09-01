package com.kirisamey.notenoughemc.emcmappers.tconstruct;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.kirisamey.notenoughemc.utils.EMCMapperUtils;
import com.mojang.logging.LogUtils;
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
import slimeknights.tconstruct.library.recipe.casting.ItemCastingRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@EMCMapper(requiredMods = "tconstruct")
public class ItemCastingMapper implements IEMCMapper<NormalizedSimpleStack, Long> {

    @Override public String getName() {
        return "tinkers' casting(item) mapper";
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
        var recipesBasin = RecipeHelper.getRecipes(recipeManager, TinkerRecipeTypes.CASTING_BASIN.get(), ItemCastingRecipe.class);
        var recipesTable = RecipeHelper.getRecipes(recipeManager, TinkerRecipeTypes.CASTING_TABLE.get(), ItemCastingRecipe.class);
        var recipes = Stream.concat(recipesBasin.stream(), recipesTable.stream());

        var debugLogger = LogUtils.getLogger().atDebug();
        recipes.forEach(recipe -> {
            var out = recipe.getOutput();
            var count = out.getCount();
            if (out.isEmpty()) return; // idk why the fuck this may be empty, but it does happen.
            var outStack = NSSItem.createItem(out);

            var items = new ArrayList<>(recipe.getCastItems());
            var fluids = recipe.getFluids();
            if (items.isEmpty()) items.add(null);

            var inputs = items.stream().flatMap(is -> fluids.stream().map(fs -> {
                Map<NormalizedSimpleStack, Integer> input = new HashMap<>();
                input.put(NSSFluid.createFluid(fs), fs.getAmount());
                if (is != null && recipe.isConsumed()) input.put(NSSItem.createItem(is), is.getCount());
                return input;
            }));

            inputs.forEach(input -> {
                debugLogger.log("out:" + outStack + ", count:" + count + ", input:" + input);
                collector.addConversion(count, outStack, input, EMCMapperUtils.FULL_BIG_FRACTION_ARITHMETIC);
            });
        });
    }
}
