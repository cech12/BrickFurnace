package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.Constants;
import de.cech12.brickfurnace.blockentity.AbstractBrickFurnaceBlockEntity;
import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.KnownIssues;
import de.cech12.brickfurnace.gametest.Platforms;
import de.cech12.brickfurnace.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/**
 * The blocks: registration, properties, menu, drops and experience.
 */
public final class BlockTests {

    private static final BlockPos POS = TestUtils.CENTER;

    private BlockTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("block/is_registered", BlockTests::isRegistered);
        tests.add("block/properties", BlockTests::properties);
        tests.add("block/faces_the_player", BlockTests::facesThePlayer);
        tests.add("block/opens_the_menu", BlockTests::opensTheMenu);
        tests.add("block/result_gives_experience_and_unlocks_the_recipe", BlockTests::resultGivesExperienceAndUnlocksTheRecipe);
        tests.add("block/drops_itself_with_a_pickaxe", BlockTests::dropsItselfWithAPickaxe);
        tests.add("block/drops_content_and_experience", BlockTests::dropsContentAndExperience);
        tests.add("block/named_furnace", BlockTests::namedFurnace);
        tests.add("block/named_furnace_drops_with_name", BlockTests::namedFurnaceDropsWithName);
        tests.add("block/drop_can_be_destroyed_by_explosions", BlockTests::dropCanBeDestroyedByExplosions);
        tests.add("block/comparator_signal", BlockTests::comparatorSignal);
    }

    /** Blocks, items, block entity and recipe types are registered with their ids (they are saved in worlds). */
    public static void isRegistered(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            Identifier id = Constants.id(kind.id());
            TestUtils.assertEquals(helper, BuiltInRegistries.BLOCK.getKey(kind.block()), id, "block id");
            TestUtils.assertEquals(helper, BuiltInRegistries.ITEM.getKey(kind.block().asItem()), id, "item id");
            var blockEntity = Furnaces.place(helper, POS, kind.block());
            TestUtils.assertEquals(helper, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()), id, "block entity type id");
            kind.block().getStateDefinition().getPossibleStates().forEach(state -> helper.assertTrue(blockEntity.getType().isValid(state), "invalid block entity type for " + state));
        }
        TestUtils.assertEquals(helper, Constants.BRICK_FURNACE_ITEM.get(), Furnaces.FURNACE.block().asItem(), "furnace item");
        TestUtils.assertEquals(helper, Constants.BRICK_BLAST_FURNACE_ITEM.get(), Furnaces.BLAST_FURNACE.block().asItem(), "blast furnace item");
        TestUtils.assertEquals(helper, Constants.BRICK_SMOKER_ITEM.get(), Furnaces.SMOKER.block().asItem(), "smoker item");
        helper.succeed();
    }

    /** Hardness, color, light and tool of the three blocks. */
    public static void properties(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            BlockState state = kind.block().defaultBlockState();
            TestUtils.assertEquals(helper, state.getDestroySpeed(helper.getLevel(), helper.absolutePos(POS)), 2F, "hardness");
            TestUtils.assertEquals(helper, kind.block().getExplosionResistance(), 6F, "explosion resistance");
            TestUtils.assertEquals(helper, state.getMapColor(helper.getLevel(), helper.absolutePos(POS)), MapColor.COLOR_RED, "map color");
            TestUtils.assertEquals(helper, state.getLightEmission(), 0, "light of " + state);
            BlockState lit = state.setValue(AbstractFurnaceBlock.LIT, true);
            TestUtils.assertEquals(helper, lit.getLightEmission(), kind.vanillaBlock().defaultBlockState().setValue(AbstractFurnaceBlock.LIT, true).getLightEmission(), "light of " + lit);
            helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), state + " is not mined with a pickaxe");
        }
        helper.succeed();
    }

    /** The front looks to the player that places the furnace. */
    public static void facesThePlayer(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                helper.setBlock(POS, Blocks.AIR);
                ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, new ItemStack(kind.block()));
                player.setYRot(direction.toYRot());
                helper.placeAt(player, player.getMainHandItem(), POS.below(), Direction.UP);
                helper.assertBlockPresent(kind.block(), POS);
                TestUtils.assertEquals(helper, helper.getBlockState(POS).getValue(AbstractFurnaceBlock.FACING), direction.getOpposite(), "front of the furnace");
                helper.assertFalse(helper.getBlockState(POS).getValue(AbstractFurnaceBlock.LIT), "the placed furnace is lit");
            }
        }
        helper.succeed();
    }

    /** Right click opens the vanilla menu (needed for recipe book and other mods) with the own name and counts the statistic. */
    public static void opensTheMenu(GameTestHelper helper) {
        List<MenuType<?>> menus = List.of(MenuType.FURNACE, MenuType.BLAST_FURNACE, MenuType.SMOKER);
        List<Identifier> stats = List.of(Stats.INTERACT_WITH_FURNACE, Stats.INTERACT_WITH_BLAST_FURNACE, Stats.INTERACT_WITH_SMOKER);
        for (Furnaces kind : Furnaces.values()) {
            AbstractBrickFurnaceBlockEntity furnace = kind.placeWithCoal(helper, POS, kind.input());
            ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, ItemStack.EMPTY);
            helper.useBlock(POS, player);
            TestUtils.assertEquals(helper, player.containerMenu.getType(), menus.get(kind.ordinal()), "opened menu");
            helper.assertTrue(player.containerMenu.getSlot(Furnaces.INPUT).container == furnace, "the menu shows another container");
            TestUtils.assertEquals(helper, player.getStats().getValue(Stats.CUSTOM.get(stats.get(kind.ordinal()))), 1, "statistic " + stats.get(kind.ordinal()));
            TestUtils.assertEquals(helper, furnace.getDisplayName(), Component.translatable("block.brickfurnace." + kind.id()), "title");
        }
        helper.succeed();
    }

    private static int experience(GameTestHelper helper) {
        return helper.getEntities(EntityTypes.EXPERIENCE_ORB).stream().mapToInt(ExperienceOrb::getValue).sum();
    }

    private static AbstractBrickFurnaceBlockEntity smeltIron(GameTestHelper helper, int count) {
        AbstractBrickFurnaceBlockEntity furnace = Furnaces.BLAST_FURNACE.placeWithCoal(helper, POS, new ItemStack(Items.RAW_IRON, count));
        for (int tick = 0; tick < count * 100; tick++) {
            Furnaces.tick(helper, furnace);
        }
        TestUtils.assertEquals(helper, furnace.getItem(Furnaces.RESULT).getCount(), count, "test setup broken: smelted iron");
        return furnace;
    }

    /** Taking the result gives the experience of the recipe (0.7 per iron ingot) and unlocks it in the recipe book. */
    public static void resultGivesExperienceAndUnlocksTheRecipe(GameTestHelper helper) {
        AbstractBrickFurnaceBlockEntity furnace = smeltIron(helper, 10);
        ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        Slot slot = player.containerMenu.getSlot(Furnaces.RESULT);
        slot.onTake(player, slot.remove(10));
        TestUtils.assertEquals(helper, experience(helper), 7, "experience of 10 iron ingots");
        var recipe = ResourceKey.<Recipe<?>>create(Registries.RECIPE, Identifier.withDefaultNamespace("iron_ingot_from_blasting_raw_iron"));
        helper.assertTrue(player.getRecipeBook().contains(recipe), "the recipe was not unlocked");
        helper.assertTrue(furnace.getItem(Furnaces.RESULT).isEmpty(), "the result was not taken");
        helper.succeed();
    }

    /** Only a pickaxe gives the drop. */
    public static void dropsItselfWithAPickaxe(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            BlockState state = kind.block().defaultBlockState();
            AbstractFurnaceBlockEntity furnace = Furnaces.place(helper, POS, kind.block());
            for (var tool : List.of(Items.WOODEN_PICKAXE, Items.NETHERITE_PICKAXE, Items.DIAMOND_AXE, Items.AIR)) {
                ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, new ItemStack(tool));
                boolean pickaxe = tool == Items.WOODEN_PICKAXE || tool == Items.NETHERITE_PICKAXE;
                TestUtils.assertEquals(helper, player.hasCorrectToolForDrops(state), pickaxe, tool + " is the correct tool for " + kind);
            }
            List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(POS), furnace);
            helper.assertTrue(drops.size() == 1 && ItemStack.matches(drops.getFirst(), new ItemStack(kind.block())), kind + " drops " + drops);
        }
        helper.succeed();
    }

    /** Breaking a furnace drops its three slots and the collected experience. */
    public static void dropsContentAndExperience(GameTestHelper helper) {
        AbstractBrickFurnaceBlockEntity furnace = smeltIron(helper, 10);
        furnace.setItem(Furnaces.INPUT, new ItemStack(Items.RAW_GOLD, 3));
        helper.destroyBlock(POS);
        helper.assertItemEntityCountIs(Items.RAW_GOLD, POS, 3, 3);
        helper.assertItemEntityCountIs(Items.IRON_INGOT, POS, 3, 10);
        helper.assertItemEntityCountIs(Items.COAL, POS, 3, 62); // 8 items per coal
        TestUtils.assertEquals(helper, experience(helper), 7, "experience of 10 iron ingots");
        helper.succeed();
    }

    /** A furnace that was renamed in an anvil shows its name in the menu. */
    public static void namedFurnace(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            AbstractFurnaceBlockEntity furnace = placeNamed(helper, kind);
            TestUtils.assertEquals(helper, furnace.getDisplayName(), Component.literal("Test"), "title of the named furnace");
        }
        helper.succeed();
    }

    private static AbstractFurnaceBlockEntity placeNamed(GameTestHelper helper, Furnaces kind) {
        helper.setBlock(POS, Blocks.AIR);
        ItemStack stack = new ItemStack(kind.block());
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("Test"));
        ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, stack);
        helper.placeAt(player, player.getMainHandItem(), POS.below(), Direction.UP);
        return helper.getBlockEntity(POS, AbstractFurnaceBlockEntity.class);
    }

    /** The dropped item of a renamed furnace keeps the name like in vanilla. */
    public static void namedFurnaceDropsWithName(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            AbstractFurnaceBlockEntity furnace = placeNamed(helper, kind);
            ItemStack drop = Block.getDrops(helper.getBlockState(POS), helper.getLevel(), helper.absolutePos(POS), furnace).getFirst();
            KnownIssues.check(helper, "KI-5: renamed furnaces lose their name when they are broken", Platforms.ALL, () ->
                    TestUtils.assertEquals(helper, drop.get(DataComponents.CUSTOM_NAME), Component.literal("Test"), "name of the dropped " + kind));
        }
        helper.succeed();
    }

    private static int explosionDrops(GameTestHelper helper, Block block) {
        LootParams.Builder params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(POS)))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 1000000F);
        return block.defaultBlockState().getDrops(params).size();
    }

    /** The drop can be destroyed by the explosion (condition survives_explosion): with a huge radius it practically never survives. */
    public static void dropCanBeDestroyedByExplosions(GameTestHelper helper) {
        for (Furnaces kind : Furnaces.values()) {
            TestUtils.assertEquals(helper, explosionDrops(helper, kind.vanillaBlock()), 0, "test setup broken: drops of an exploded vanilla furnace");
            KnownIssues.check(helper, "KI-6: furnaces always survive explosions as item", Platforms.ALL, () ->
                    TestUtils.assertEquals(helper, explosionDrops(helper, kind.block()), 0, "drops of an exploded " + kind));
        }
        helper.succeed();
    }

    /** The comparator signal follows the fill level like the vanilla one. */
    public static void comparatorSignal(GameTestHelper helper) {
        BlockPos vanillaPos = POS.east(2);
        for (Furnaces kind : Furnaces.values()) {
            for (int count : new int[]{0, 1, 32, 64}) {
                for (var entry : Map.of(POS, kind.block(), vanillaPos, kind.vanillaBlock()).entrySet()) {
                    Furnaces.fill(Furnaces.place(helper, entry.getKey(), entry.getValue()), new ItemStack(Items.COBBLESTONE, count), ItemStack.EMPTY, new ItemStack(Items.STONE, count));
                }
                int signal = helper.getBlockState(POS).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POS), Direction.NORTH);
                TestUtils.assertEquals(helper, signal, helper.getBlockState(vanillaPos).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(vanillaPos), Direction.NORTH), "signal with " + count + " items");
                helper.assertTrue(helper.getBlockState(POS).hasAnalogOutputSignal() && signal > 0 == count > 0, "signal " + signal + " with " + count + " items");
            }
        }
        helper.succeed();
    }

}
