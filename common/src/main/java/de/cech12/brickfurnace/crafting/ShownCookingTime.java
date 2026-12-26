package de.cech12.brickfurnace.crafting;

import de.cech12.brickfurnace.platform.Services;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Cooking time of recipes that is shown by recipe viewers. Since Minecraft 26.3 the recipes of smokers and blast furnaces
 * contain the time of a normal furnace, these blocks need half of it.
 */
public final class ShownCookingTime {

    private ShownCookingTime() {}

    /**
     * @param recipe a vanilla recipe or a recipe of this mod
     * @return ticks that the brick furnace of this recipe needs
     */
    public static int get(@NotNull AbstractCookingRecipe recipe) {
        boolean isSmoking = recipe instanceof BrickSmokingRecipe;
        boolean isBlasting = recipe instanceof BrickBlastingRecipe;
        int cookingTime = recipe.cookingTime();
        if (!isSmoking && !isBlasting && !(recipe instanceof BrickSmeltingRecipe)) {
            cookingTime = (int) (cookingTime * Services.CONFIG.getCookTimeFactor());
        }
        boolean isFast = isSmoking || isBlasting || recipe.getType() == RecipeType.SMOKING || recipe.getType() == RecipeType.BLASTING;
        return isFast ? (int) Math.ceil(cookingTime / 2F) : cookingTime;
    }

    /** Replaces the cooking time of the displays of a recipe with the time that the brick furnace needs. */
    static List<RecipeDisplay> apply(@NotNull AbstractCookingRecipe recipe, @NotNull List<RecipeDisplay> displays) {
        int cookingTime = get(recipe);
        return displays.stream().map(display -> display instanceof FurnaceRecipeDisplay furnace
                ? new FurnaceRecipeDisplay(furnace.ingredient(), furnace.fuel(), furnace.result(), furnace.craftingStation(), cookingTime, furnace.experience())
                : display).toList();
    }

}
