package de.cech12.brickfurnace.gametest.tests;

import de.cech12.brickfurnace.gametest.BrickFurnaceGameTests;
import de.cech12.brickfurnace.gametest.Furnaces;
import de.cech12.brickfurnace.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Villagers use the brick blast furnace (armorer) and the brick smoker (butcher) as workplace.
 */
public final class VillagerTests {

    private static final BlockPos POS = TestUtils.CENTER;

    private VillagerTests() {}

    public static void register(BrickFurnaceGameTests.TestCollector tests) {
        tests.add("villager/blast_furnace_is_an_armorer_workplace", helper -> isWorkplace(helper, Furnaces.BLAST_FURNACE, PoiTypeIds.ARMORER));
        tests.add("villager/smoker_is_a_butcher_workplace", helper -> isWorkplace(helper, Furnaces.SMOKER, PoiTypeIds.BUTCHER));
        tests.add("villager/furnace_is_no_workplace", VillagerTests::furnaceIsNoWorkplace);
        tests.add("villager/becomes_armorer", helper -> getsProfession(helper, Furnaces.BLAST_FURNACE, VillagerProfession.ARMORER));
        tests.add("villager/becomes_butcher", helper -> getsProfession(helper, Furnaces.SMOKER, VillagerProfession.BUTCHER));
    }

    /** All states (directions, lit) are registered, the vanilla blocks still work and the placed block is found by villagers. */
    private static void isWorkplace(GameTestHelper helper, Furnaces kind, ResourceKey<PoiType> workplace) {
        for (Block block : new Block[]{kind.block(), kind.vanillaBlock()}) {
            block.getStateDefinition().getPossibleStates().forEach(state -> {
                Holder<PoiType> type = PoiTypes.forState(state).orElse(null);
                helper.assertTrue(type != null && type.is(workplace), "workplace of " + state + " is " + type);
                helper.assertTrue(type.value().is(state), "the workplace type does not contain " + state);
                helper.assertTrue(type.is(PoiTypeTags.ACQUIRABLE_JOB_SITE), workplace + " cannot be used by villagers");
            });
        }
        helper.setBlock(POS, kind.block());
        long found = helper.getLevel().getPoiManager().getInRange(type -> type.is(workplace), helper.absolutePos(POS), 1, PoiManager.Occupancy.HAS_SPACE).count();
        TestUtils.assertEquals(helper, found, 1L, "number of workplaces at the block");
        helper.succeed();
    }

    public static void furnaceIsNoWorkplace(GameTestHelper helper) {
        Furnaces.FURNACE.block().getStateDefinition().getPossibleStates().forEach(state -> helper.assertTrue(PoiTypes.forState(state).isEmpty(), state + " is a workplace"));
        helper.succeed();
    }

    /** A villager without profession that lives next to the block takes the profession. */
    private static void getsProfession(GameTestHelper helper, Furnaces kind, ResourceKey<VillagerProfession> profession) {
        // a small cell, so that the villager cannot reach the workplaces of other tests
        for (BlockPos wall : BlockPos.betweenClosed(POS.offset(-1, 0, -1), POS.offset(2, 1, 1))) {
            helper.setBlock(wall, Blocks.GLASS);
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS.above(), Blocks.AIR);
        helper.setBlock(POS.east(), kind.block());
        Villager villager = helper.spawn(EntityTypes.VILLAGER, POS);
        helper.succeedWhen(() -> helper.assertTrue(villager.getVillagerData().profession().is(profession), "the villager is " + villager.getVillagerData().profession()));
    }

}
