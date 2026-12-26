package de.cech12.brickfurnace.gametest.tests;

import com.mojang.serialization.JsonOps;
import de.cech12.brickfurnace.Constants;
import de.cech12.brickfurnace.blockentity.AbstractBrickFurnaceBlockEntity;
import de.cech12.brickfurnace.crafting.BrickBlastingRecipe;
import de.cech12.brickfurnace.crafting.BrickSmeltingRecipe;
import de.cech12.brickfurnace.crafting.BrickSmokingRecipe;
import de.cech12.brickfurnace.crafting.ShownCookingTime;
import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Config;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.GameTestPlatform;
import de.cech12.brickfurnace.gametest.Platforms;
import de.cech12.brickfurnace.gametest.TestUtils;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The recipe types brickfurnace:smelting, brickfurnace:blasting and brickfurnace:smoking for data packs. The recipes
 * used here are in data/brickfurnace/recipe/gametest of the gametest resources.
 */
public final class RecipeTypeTests {

    private RecipeTypeTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("recipe_type/smelting", RecipeTypeTests::smelting);
        tests.add("recipe_type/smoking", RecipeTypeTests::smoking);
        tests.add("recipe_type/blasting", RecipeTypeTests::blasting);
        tests.add("recipe_type/data_pack_recipes_replace_vanilla_recipes", RecipeTypeTests::dataPackRecipesReplaceVanillaRecipes);
        tests.add("recipe_type/works_without_vanilla_recipes", RecipeTypeTests::worksWithoutVanillaRecipes);
        tests.add("recipe_type/cook_time_factor_is_not_applied", RecipeTypeTests::cookTimeFactorIsNotApplied);
        tests.add("recipe_type/vanilla_recipes_are_converted", RecipeTypeTests::vanillaRecipesAreConverted);
        tests.add("recipe_type/shown_time_is_the_real_time", RecipeTypeTests::shownTimeIsTheRealTime);
        tests.add("recipe_type/serializers", RecipeTypeTests::serializers);
        tests.add("recipe_type/blasting_serializer", RecipeTypeTests::blastingSerializer);
        tests.add("recipe_type/recipes_are_sent_to_clients", RecipeTypeTests::recipesAreSentToClients);
    }

    private static AbstractFurnaceBlockEntity furnace(GameTestHelper helper, Block block, Item input) {
        AbstractFurnaceBlockEntity furnace = Furnaces.place(helper, TestUtils.CENTER, block);
        Furnaces.fill(furnace, new ItemStack(input), new ItemStack(Items.COAL), ItemStack.EMPTY);
        return furnace;
    }

    /** The recipe works in this brick furnace with its own cooking time (the fast furnaces need half of it like in vanilla), but not in the vanilla and the other brick furnaces. */
    private static void assertRecipe(GameTestHelper helper, Furnaces kind, Item input, Item result) {
        AbstractFurnaceBlockEntity furnace = furnace(helper, kind.block(), input);
        TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, furnace, 250), kind == Furnaces.FURNACE ? 40 : 20, "cooking ticks of " + input + " in " + kind);
        helper.assertTrue(furnace.getItem(Furnaces.RESULT).is(result), "result of " + input + " in " + kind + " is " + furnace.getItem(Furnaces.RESULT));
        for (Furnaces other : Furnaces.values()) {
            TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, furnace(helper, other.vanillaBlock(), input), 250), -1, "ticks in vanilla " + other);
            if (other != kind) {
                AbstractFurnaceBlockEntity otherFurnace = furnace(helper, other.block(), input);
                Furnaces.ticksUntilResult(helper, otherFurnace, 250);
                helper.assertFalse(otherFurnace.getItem(Furnaces.RESULT).is(result), other + " uses the recipe of " + kind);
            }
        }
    }

    public static void smelting(GameTestHelper helper) {
        assertRecipe(helper, Furnaces.FURNACE, Items.WHEAT, Items.BREAD);
        helper.succeed();
    }

    public static void smoking(GameTestHelper helper) {
        assertRecipe(helper, Furnaces.SMOKER, Items.WHEAT, Items.COOKIE);
        helper.succeed();
    }

    public static void blasting(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Constants.id("gametest/blasting"))).isPresent(), "test setup broken: recipe is missing");
        assertRecipe(helper, Furnaces.BLAST_FURNACE, Items.SUGAR, Items.PAPER);
        helper.succeed();
    }

    /** The special recipe has priority over a vanilla recipe with the same input (cactus: green dye). */
    public static void dataPackRecipesReplaceVanillaRecipes(GameTestHelper helper) {
        AbstractFurnaceBlockEntity brick = furnace(helper, Furnaces.FURNACE.block(), Items.CACTUS);
        Furnaces.ticksUntilResult(helper, brick, 250);
        helper.assertTrue(brick.getItem(Furnaces.RESULT).is(Items.SLIME_BALL), "the brick furnace produces " + brick.getItem(Furnaces.RESULT));
        AbstractFurnaceBlockEntity vanilla = furnace(helper, Furnaces.FURNACE.vanillaBlock(), Items.CACTUS);
        Furnaces.ticksUntilResult(helper, vanilla, 250);
        helper.assertTrue(vanilla.getItem(Furnaces.RESULT).is(Items.DYE.green()), "the vanilla furnace produces " + vanilla.getItem(Furnaces.RESULT));
        helper.succeed();
    }

    /** The options that restrict vanilla recipes do not affect the special recipes. */
    public static void worksWithoutVanillaRecipes(GameTestHelper helper) {
        Config.with(Map.of("VANILLA_RECIPES_ENABLED", false, "RECIPE_BLOCKED_LIST", "brickfurnace:gametest/smelting"), () -> {
            assertRecipe(helper, Furnaces.FURNACE, Items.WHEAT, Items.BREAD);
            assertRecipe(helper, Furnaces.SMOKER, Items.WHEAT, Items.COOKIE);
        });
        helper.succeed();
    }

    /** The cook time factor is relative to vanilla furnaces, the time of special recipes is used as it is. */
    public static void cookTimeFactorIsNotApplied(GameTestHelper helper) {
        Config.with("COOK_TIME_FACTOR", 3, () -> assertRecipe(helper, Furnaces.FURNACE, Items.WHEAT, Items.BREAD));
        helper.succeed();
    }

    /** Converts all vanilla recipes of a type and checks that everything except type, station and time is kept. */
    private static <T extends AbstractCookingRecipe> void assertConverted(GameTestHelper helper, Class<T> type, RecipeType<T> vanillaType, Furnaces kind,
                                                                          RecipeType<?> expectedType, Function<T, ? extends AbstractCookingRecipe> convert, double factor) {
        List<T> recipes = helper.getLevel().recipeAccess().getRecipes().stream().map(holder -> (Recipe<?>) holder.value())
                .filter(recipe -> recipe.getType() == vanillaType).map(type::cast).toList();
        helper.assertTrue(recipes.size() > 5, "test setup broken: only " + recipes.size() + " recipes of " + type);
        for (T recipe : recipes) {
            AbstractCookingRecipe converted = convert.apply(recipe);
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(recipe.input().items().findFirst().orElseThrow()));
            ItemStack result = converted.assemble(input);
            helper.assertTrue(converted.matches(input, helper.getLevel()) && ItemStack.matches(result, recipe.assemble(input)), "wrong result: " + result);
            TestUtils.assertEquals(helper, converted.getType(), expectedType, "type of the converted recipe for " + result);
            TestUtils.assertEquals(helper, converted.experience(), recipe.experience(), "experience of " + result);
            TestUtils.assertEquals(helper, converted.cookingTime(), (int) (recipe.cookingTime() * factor), "cooking time of " + result);
            TestUtils.assertEquals(helper, converted.category(), recipe.category(), "category of " + result);
            TestUtils.assertEquals(helper, converted.group(), recipe.group(), "group of " + result);
            TestUtils.assertEquals(helper, converted.recipeBookCategory(), recipe.recipeBookCategory(), "recipe book category of " + result);
            TestUtils.assertEquals(helper, ((FurnaceRecipeDisplay) converted.display().getFirst()).craftingStation(),
                    new SlotDisplay.ItemSlotDisplay(kind.block().asItem()), "shown crafting station of " + result);
            int shownTime = (int) (recipe.cookingTime() * factor) / (kind == Furnaces.FURNACE ? 1 : 2);
            TestUtils.assertEquals(helper, ((FurnaceRecipeDisplay) converted.display().getFirst()).duration(), shownTime, "cooking time shown by JEI for " + result);
            TestUtils.assertEquals(helper, ShownCookingTime.get(recipe), shownTime, "cooking time shown by REI for " + result);
        }
    }

    /** Recipe viewers show the vanilla recipes as recipes of the brick furnaces with the configured cooking time. */
    public static void vanillaRecipesAreConverted(GameTestHelper helper) {
        for (double factor : new double[]{1, 0.5}) {
            Config.with("COOK_TIME_FACTOR", factor, () -> {
                assertConverted(helper, SmeltingRecipe.class, RecipeType.SMELTING, Furnaces.FURNACE, Constants.SMELTING_RECIPE_TYPE.get(), BrickSmeltingRecipe::convert, factor);
                assertConverted(helper, BlastingRecipe.class, RecipeType.BLASTING, Furnaces.BLAST_FURNACE, Constants.BLASTING_RECIPE_TYPE.get(), BrickBlastingRecipe::convert, factor);
                assertConverted(helper, SmokingRecipe.class, RecipeType.SMOKING, Furnaces.SMOKER, Constants.SMOKING_RECIPE_TYPE.get(), BrickSmokingRecipe::convert, factor);
            });
        }
        helper.succeed();
    }

    /** Recipe viewers show the time that the brick furnaces really need, for vanilla recipes and for special recipes. */
    public static void shownTimeIsTheRealTime(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            for (Item input : List.of(kind.input().getItem(), kind == Furnaces.BLAST_FURNACE ? Items.SUGAR : Items.WHEAT)) {
                for (double factor : new double[]{1, 0.5}) {
                    Config.with("COOK_TIME_FACTOR", factor, () -> {
                        AbstractFurnaceBlockEntity furnace = furnace(helper, kind.block(), input);
                        AbstractCookingRecipe recipe = ((AbstractBrickFurnaceBlockEntity) furnace).getRecipe().value();
                        TestUtils.assertEquals(helper, ShownCookingTime.get(recipe), Furnaces.ticksUntilResult(helper, furnace, 250),
                                "shown cooking time of " + input + " in " + kind + " with factor " + factor);
                    });
                }
            }
        }
        helper.succeed();
    }

    /** Writes and reads a recipe as json (data pack) and as network data (synchronization of NeoForge, recipe viewers). */
    private static void assertRoundTrip(GameTestHelper helper, AbstractCookingRecipe recipe, String name) {
        var registries = helper.getLevel().registryAccess();
        var id = BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer());
        TestUtils.assertEquals(helper, id, Constants.id(name), "id of the serializer");
        TestUtils.assertEquals(helper, BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()), Constants.id(name), "id of the recipe type");
        var ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        var json = Recipe.DIRECT_CODEC.encodeStart(ops, recipe).getOrThrow();
        Recipe<?> fromJson = Recipe.DIRECT_CODEC.parse(ops, json).getOrThrow();
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        Recipe.STREAM_CODEC.encode(buffer, recipe);
        Recipe<?> fromNetwork = Recipe.STREAM_CODEC.decode(buffer);
        for (Recipe<?> copy : List.of(fromJson, fromNetwork)) {
            TestUtils.assertEquals(helper, copy.getClass(), recipe.getClass(), "class of the loaded recipe");
            TestUtils.assertEquals(helper, copy.getType(), recipe.getType(), "type of the loaded recipe");
            TestUtils.assertEquals(helper, Recipe.DIRECT_CODEC.encodeStart(ops, copy).getOrThrow(), json, "json of the loaded recipe");
        }
    }

    private static <T extends AbstractCookingRecipe> T first(GameTestHelper helper, Class<T> type) {
        return helper.getLevel().recipeAccess().getRecipes().stream().map(holder -> (Object) holder.value()).filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    public static void serializers(GameTestHelper helper) {
        assertRoundTrip(helper, BrickSmeltingRecipe.convert(first(helper, SmeltingRecipe.class)), Constants.SMELTING_NAME);
        assertRoundTrip(helper, BrickSmokingRecipe.convert(first(helper, SmokingRecipe.class)), Constants.SMOKING_NAME);
        helper.succeed();
    }

    public static void blastingSerializer(GameTestHelper helper) {
        BrickBlastingRecipe recipe = BrickBlastingRecipe.convert(first(helper, BlastingRecipe.class));
        TestUtils.noException(helper, "saving and loading a blasting recipe", () -> assertRoundTrip(helper, recipe, Constants.BLASTING_NAME));
        helper.succeed();
    }

    /** JEI showed no recipes on dedicated servers, because the clients did not get them. */
    public static void recipesAreSentToClients(GameTestHelper helper) {
        if (Platforms.FORGE.equals(Platforms.current())) {
            helper.succeed(); // no JEI integration
            return;
        }
        var server = helper.getLevel().getServer();
        for (RecipeType<?> type : List.<RecipeType<?>>of(Constants.BLASTING_RECIPE_TYPE.get(), Constants.SMELTING_RECIPE_TYPE.get(), Constants.SMOKING_RECIPE_TYPE.get(), RecipeType.BLASTING, RecipeType.SMELTING, RecipeType.SMOKING)) {
            var recipe = helper.getLevel().recipeAccess().getRecipes().stream().filter(holder -> holder.value().getType() == type).findFirst();
            helper.assertTrue(recipe.isPresent(), "test setup broken: no recipe of the type " + type);
            helper.assertTrue(GameTestPlatform.INSTANCE.isSentToClients(server, recipe.get().value()), "the recipe " + recipe.get().id() + " is not sent to the clients");
        }
        helper.succeed();
    }

}
