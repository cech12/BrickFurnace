package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.blockentity.AbstractBrickFurnaceBlockEntity;
import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Config;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.KnownIssues;
import de.cech12.brickfurnace.gametest.Platforms;
import de.cech12.brickfurnace.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.List;

/**
 * Cooking with vanilla recipes: behaves exactly like the vanilla furnaces with the default config, and the config
 * options for the cook time, the burn time and the vanilla recipes.
 */
public final class CookingTests {

    private static final BlockPos POS = TestUtils.CENTER;
    private static final BlockPos VANILLA_POS = TestUtils.CENTER.east(2);

    private CookingTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("cooking/furnace_cooks_in_the_world", helper -> cooksInTheWorld(helper, Furnaces.FURNACE));
        tests.add("cooking/blast_furnace_cooks_in_the_world", helper -> cooksInTheWorld(helper, Furnaces.BLAST_FURNACE));
        tests.add("cooking/smoker_cooks_in_the_world", helper -> cooksInTheWorld(helper, Furnaces.SMOKER));
        tests.add("cooking/furnace_equals_vanilla", helper -> equalsVanilla(helper, Furnaces.FURNACE));
        tests.add("cooking/blast_furnace_equals_vanilla", helper -> equalsVanilla(helper, Furnaces.BLAST_FURNACE));
        tests.add("cooking/smoker_equals_vanilla", helper -> equalsVanilla(helper, Furnaces.SMOKER));
        tests.add("cooking/changed_input_equals_vanilla", CookingTests::changedInputEqualsVanilla);
        tests.add("cooking/only_uses_recipes_of_its_kind", CookingTests::onlyUsesRecipesOfItsKind);
        tests.add("cooking/progress_is_saved", CookingTests::progressIsSaved);
        tests.add("cooking/progress_for_other_mods", CookingTests::progressForOtherMods);
        tests.add("cooking/cook_time_factor", CookingTests::cookTimeFactor);
        tests.add("cooking/cook_time_factor_zero", CookingTests::cookTimeFactorZero);
        tests.add("cooking/cook_time_factor_reduced_while_cooking", CookingTests::cookTimeFactorReducedWhileCooking);
        tests.add("cooking/burn_time_factor", CookingTests::burnTimeFactor);
        tests.add("cooking/burn_time_factor_zero", CookingTests::burnTimeFactorZero);
        tests.add("cooking/vanilla_recipes_can_be_disabled", CookingTests::vanillaRecipesCanBeDisabled);
        tests.add("cooking/recipes_can_be_blocked", CookingTests::recipesCanBeBlocked);
        tests.add("cooking/invalid_blocked_recipe", CookingTests::invalidBlockedRecipe);
    }

    /** The placed block really ticks: it is lit, uses up the fuel and needs the vanilla cooking time. */
    private static void cooksInTheWorld(GameTestHelper helper, Furnaces kind) {
        AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, kind.input());
        long start = helper.getTick();
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(Furnaces.isLit(helper, furnace), "the furnace is not lit");
            helper.assertValueEqual(furnace.getItem(Furnaces.FUEL).getCount(), 63, "remaining coal");
            helper.assertTrue(furnace.getItem(Furnaces.RESULT).isEmpty(), "the item is already cooked");
            helper.succeedWhen(() -> {
                helper.assertTrue(furnace.getItem(Furnaces.RESULT).is(kind.result()), "result slot contains " + furnace.getItem(Furnaces.RESULT));
                helper.assertTrue(furnace.getItem(Furnaces.INPUT).isEmpty(), "the input was not used up");
                long ticks = helper.getTick() - start;
                helper.assertTrue(Math.abs(ticks - kind.cookingTime()) <= 2, "cooked in " + ticks + " instead of " + kind.cookingTime() + " ticks");
            });
        });
    }

    private record Setup(String name, ItemStack input, ItemStack fuel, ItemStack result) {}

    /** Runs a brick and a vanilla furnace side by side and compares block state and saved data after every tick. */
    private static void compare(GameTestHelper helper, String name, AbstractFurnaceBlockEntity brick, AbstractFurnaceBlockEntity vanilla, int ticks) {
        for (int tick = 0; tick <= ticks; tick++) {
            TestUtils.assertEquals(helper, Furnaces.save(helper, brick), Furnaces.save(helper, vanilla), name + ": data after " + tick + " ticks");
            TestUtils.assertEquals(helper, Furnaces.isLit(helper, brick), Furnaces.isLit(helper, vanilla), name + ": lit after " + tick + " ticks");
            Furnaces.tick(helper, brick);
            Furnaces.tick(helper, vanilla);
        }
    }

    /** With the default config a brick furnace behaves in every tick exactly like the vanilla one. */
    private static void equalsVanilla(GameTestHelper helper, Furnaces kind) {
        ItemStack input = kind.input().copyWithCount(3);
        ItemStack coal = new ItemStack(Items.COAL, 2);
        for (Setup setup : List.of(
                new Setup("fuel runs out while cooking", input, new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY),
                new Setup("coal", input, coal, ItemStack.EMPTY),
                new Setup("lava bucket", input, new ItemStack(Items.LAVA_BUCKET), ItemStack.EMPTY),
                new Setup("no fuel", input, ItemStack.EMPTY, ItemStack.EMPTY),
                new Setup("item without burn time", input, new ItemStack(Items.STICK, 0), ItemStack.EMPTY),
                new Setup("no input", ItemStack.EMPTY, coal, ItemStack.EMPTY),
                new Setup("input without recipe", new ItemStack(Items.STICK), coal, ItemStack.EMPTY),
                new Setup("results are stacked", input, coal, new ItemStack(kind.result(), 5)),
                new Setup("result slot becomes full", input, coal, new ItemStack(kind.result(), 63)),
                new Setup("other item in the result slot", input, coal, new ItemStack(Items.DIRT)))) {
            AbstractFurnaceBlockEntity brick = Furnaces.place(helper, POS, kind.block());
            AbstractFurnaceBlockEntity vanilla = Furnaces.place(helper, VANILLA_POS, kind.vanillaBlock());
            Furnaces.fill(brick, setup.input(), setup.fuel(), setup.result());
            Furnaces.fill(vanilla, setup.input(), setup.fuel(), setup.result());
            compare(helper, setup.name(), brick, vanilla, 3 * kind.cookingTime() + 50);
        }
        helper.succeed();
    }

    /** Changes of the slots while cooking, incl. the wet sponge that fills a bucket in the fuel slot. */
    public static void changedInputEqualsVanilla(GameTestHelper helper) {
        AbstractFurnaceBlockEntity brick = Furnaces.place(helper, POS, Furnaces.FURNACE.block());
        AbstractFurnaceBlockEntity vanilla = Furnaces.place(helper, VANILLA_POS, Furnaces.FURNACE.vanillaBlock());
        record Change(String name, int slot, ItemStack stack) {}
        for (Change change : List.of(
                new Change("wet sponge", Furnaces.INPUT, new ItemStack(Items.WET_SPONGE)),
                new Change("lava as fuel", Furnaces.FUEL, new ItemStack(Items.LAVA_BUCKET)),
                new Change("bucket filled by the sponge", Furnaces.RESULT, ItemStack.EMPTY),
                new Change("cobblestone", Furnaces.INPUT, new ItemStack(Items.COBBLESTONE, 4)),
                new Change("other recipe", Furnaces.INPUT, new ItemStack(Items.SAND, 4)),
                new Change("more of the same item", Furnaces.INPUT, new ItemStack(Items.SAND, 8)),
                new Change("no recipe", Furnaces.INPUT, new ItemStack(Items.STICK, 4)),
                new Change("empty", Furnaces.INPUT, ItemStack.EMPTY),
                new Change("cobblestone with a blocked result", Furnaces.INPUT, new ItemStack(Items.COBBLESTONE, 4)),
                new Change("free result", Furnaces.RESULT, ItemStack.EMPTY))) {
            brick.setItem(change.slot(), change.stack().copy());
            vanilla.setItem(change.slot(), change.stack().copy());
            // 250 ticks: one item is finished, the next one is in progress when the next change follows
            compare(helper, change.name(), brick, vanilla, 250);
        }
        helper.assertTrue(brick.getItem(Furnaces.FUEL).is(Items.WATER_BUCKET), "test setup broken: fuel slot contains " + brick.getItem(Furnaces.FUEL));
        helper.succeed();
    }

    /** The smoker does not smelt cobblestone, the blast furnace does not cook fish... */
    public static void onlyUsesRecipesOfItsKind(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            for (Furnaces other : Furnaces.values()) {
                boolean expected = kind == other || kind == Furnaces.FURNACE;
                AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, other.input());
                int ticks = Furnaces.ticksUntilResult(helper, furnace, 250);
                helper.assertTrue(ticks > 0 == expected, kind + " with " + other.input() + ": result after " + ticks + " ticks");
                helper.assertTrue(expected || !Furnaces.isLit(helper, furnace) && furnace.getItem(Furnaces.FUEL).getCount() == 64, kind + " burns for " + other.input());
            }
        }
        helper.succeed();
    }

    /** Leaving the world while cooking: the furnace continues where it stopped. */
    public static void progressIsSaved(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, kind.input());
            for (int tick = 0; tick < 60; tick++) {
                Furnaces.tick(helper, furnace);
            }
            var saved = Furnaces.save(helper, furnace);
            AbstractFurnaceBlockEntity loaded = Furnaces.place(helper, POS, kind.block());
            loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
            TestUtils.assertEquals(helper, Furnaces.save(helper, loaded), saved, "loaded data");
            TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, loaded, 250), kind.cookingTime() - 60, "remaining ticks of " + kind);
        }
        helper.succeed();
    }

    /** The values that The One Probe shows (NeoForge): remaining burn time and cooking progress. */
    public static void progressForOtherMods(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, kind.input());
            for (int tick = 0; tick < 30; tick++) {
                Furnaces.tick(helper, furnace);
            }
            TestUtils.assertEquals(helper, furnace.getCookingTimer(), 30, "cooking progress of " + kind);
            TestUtils.assertEquals(helper, furnace.getCookingTotalTime(), kind.cookingTime(), "cooking time of " + kind);
            // coal burns 1600 ticks in a furnace and 800 in the fast ones, the first tick only lights the furnace
            TestUtils.assertEquals(helper, furnace.getLitTotalTime(), (kind == Furnaces.FURNACE ? 1600 : 800) - 29, "remaining burn time of " + kind);
        }
        helper.succeed();
    }

    private static int cookingTicks(GameTestHelper helper, Furnaces kind, double factor) {
        int[] ticks = new int[1];
        Config.with("COOK_TIME_FACTOR", factor, () -> {
            AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, kind.input().copyWithCount(2));
            ticks[0] = Furnaces.ticksUntilResult(helper, furnace, 1000);
            // regression (changelog): the factor was ignored for the first item
            TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, furnace, 1000), ticks[0], "ticks for the second item");
        });
        return ticks[0];
    }

    /** The cook time factor changes the cooking time of all three furnaces, for the first and all following items. */
    public static void cookTimeFactor(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            for (double factor : new double[]{0.1, 0.5, 1, 2, 4}) {
                TestUtils.assertEquals(helper, cookingTicks(helper, kind, factor), (int) (kind.cookingTime() * factor), "cooking ticks of " + kind + " with factor " + factor);
            }
        }
        helper.succeed();
    }

    /** The minimum of the option is 0: cooking should be (nearly) instant. */
    public static void cookTimeFactorZero(GameTestHelper helper) {
        Config.with("COOK_TIME_FACTOR", 0, () -> {
            AbstractBrickFurnaceBlockEntity furnace = Furnaces.FURNACE.placeWithCoal(helper, POS, Furnaces.FURNACE.input());
            int ticks = Furnaces.ticksUntilResult(helper, furnace, 2000);
            KnownIssues.check(helper, "KI-1: nothing is cooked with cook time factor 0", Platforms.ALL, () ->
                    helper.assertTrue(ticks > 0, "nothing was cooked in 2000 ticks, but " + (64 - furnace.getItem(Furnaces.FUEL).getCount()) + " coal was burned"));
        });
        helper.succeed();
    }

    /** An item that is already longer in the furnace than the new cooking time must be finished. */
    public static void cookTimeFactorReducedWhileCooking(GameTestHelper helper) {
        AbstractBrickFurnaceBlockEntity furnace = Furnaces.FURNACE.placeWithCoal(helper, POS, Furnaces.FURNACE.input());
        TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, furnace, 150), -1, "ticks until the result with the default config");
        Config.with("COOK_TIME_FACTOR", 0.5, () -> {
            int ticks = Furnaces.ticksUntilResult(helper, furnace, 2000);
            KnownIssues.check(helper, "KI-2: furnaces never finish if the cook time is reduced while cooking", Platforms.ALL, () ->
                    helper.assertTrue(ticks > 0, "the item was not finished in 2000 ticks after reducing the cook time factor"));
        });
        helper.succeed();
    }

    /** The burn time factor changes how long one fuel item burns. */
    public static void burnTimeFactor(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            for (double factor : new double[]{0.5, 1, 2, 10}) {
                Config.with("BURN_TIME_FACTOR", factor, () -> {
                    AbstractFurnaceBlockEntity furnace = Furnaces.place(helper, POS, kind.block());
                    Furnaces.fill(furnace, kind.input().copyWithCount(64), new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY);
                    int ticks = 0;
                    do {
                        Furnaces.tick(helper, furnace);
                        ticks++;
                    } while (Furnaces.isLit(helper, furnace) && ticks < 5000);
                    // planks burn 300 ticks in a furnace and 150 in the fast ones, the last tick switches off
                    int expected = (int) ((kind == Furnaces.FURNACE ? 300 : 150) * factor);
                    TestUtils.assertEquals(helper, ticks - 1, expected, "burning ticks of planks in " + kind + " with factor " + factor);
                });
            }
        }
        helper.succeed();
    }

    /** With burn time factor 0 fuel does not burn. It is not used up, either. */
    public static void burnTimeFactorZero(GameTestHelper helper) {
        Config.with("BURN_TIME_FACTOR", 0, () -> {
            AbstractBrickFurnaceBlockEntity furnace = Furnaces.FURNACE.placeWithCoal(helper, POS, Furnaces.FURNACE.input());
            TestUtils.assertEquals(helper, Furnaces.ticksUntilResult(helper, furnace, 300), -1, "ticks until the result");
            helper.assertFalse(Furnaces.isLit(helper, furnace), "the furnace is lit");
            TestUtils.assertEquals(helper, furnace.getItem(Furnaces.FUEL).getCount(), 64, "remaining coal");
        });
        helper.succeed();
    }

    private static boolean cooks(GameTestHelper helper, Furnaces kind, ItemStack input) {
        AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, input);
        boolean cooks = Furnaces.ticksUntilResult(helper, furnace, 250) > 0;
        TestUtils.assertEquals(helper, furnace.getItem(Furnaces.FUEL).getCount(), cooks ? 63 : 64, "remaining coal of " + kind + " with " + input);
        return cooks;
    }

    /** Without vanilla recipes only the special recipes of data packs are used (see RecipeTypeTests). */
    public static void vanillaRecipesCanBeDisabled(GameTestHelper helper) {
        Config.with("VANILLA_RECIPES_ENABLED", false, () -> {
            for (Furnaces kind : Furnaces.values()) {
                helper.assertFalse(cooks(helper, kind, kind.input()), kind + " uses vanilla recipes although they are disabled");
            }
        });
        helper.succeed();
    }

    /** Single vanilla recipes can be blocked by their id. Other recipes with the same input still work. */
    public static void recipesCanBeBlocked(GameTestHelper helper) {
        ItemStack potato = new ItemStack(Items.POTATO);
        // spaces, missing namespace, other mods and unknown recipes are allowed in the list
        for (String list : List.of("baked_potato", "minecraft:baked_potato", " baked_potato ", "stone,baked_potato", "stone , minecraft:baked_potato , othermod:other_baked_food")) {
            Config.with("RECIPE_BLOCKED_LIST", list, () -> {
                helper.assertFalse(cooks(helper, Furnaces.FURNACE, potato), "the recipe is not blocked by '" + list + "'");
                helper.assertTrue(cooks(helper, Furnaces.SMOKER, potato), "the smoking recipe is blocked by '" + list + "'");
                helper.assertTrue(cooks(helper, Furnaces.FURNACE, Furnaces.SMOKER.input()), "another recipe is blocked by '" + list + "'");
            });
        }
        Config.with("RECIPE_BLOCKED_LIST", "othermod:baked_potato", () ->
                helper.assertTrue(cooks(helper, Furnaces.FURNACE, potato), "the vanilla recipe is blocked by a recipe of another mod with the same name"));
        Config.with("RECIPE_BLOCKED_LIST", "baked_potato_from_smoking", () ->
                helper.assertFalse(cooks(helper, Furnaces.SMOKER, potato), "the smoking recipe is not blocked"));
        helper.succeed();
    }

    /** A typo in the blocked list must not crash the game. */
    public static void invalidBlockedRecipe(GameTestHelper helper) {
        KnownIssues.run(helper, "KI-3: an invalid id in the recipe blocked list crashes the game", Platforms.ALL, () ->
                Config.with("RECIPE_BLOCKED_LIST", "Baked Potato", () ->
                        TestUtils.noException(helper, "cooking with an invalid id in the blocked list", () ->
                                Furnaces.ticksUntilResult(helper, Furnaces.FURNACE.placeWithCoal(helper, POS, Furnaces.FURNACE.input()), 10))));
    }

}
