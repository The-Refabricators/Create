package com.simibubi.create.infrastructure.gametest.tests;

import static com.simibubi.create.infrastructure.gametest.CreateGameTestHelper.TEN_SECONDS;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.fabric.transfer.TransactionSuccessCallback;
import com.simibubi.create.infrastructure.fabric.transfer.TransferUtil;
import com.simibubi.create.infrastructure.gametest.CreateGameTestHelper;
import com.simibubi.create.infrastructure.gametest.GameTestGroup;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

@GameTestGroup(path = "regressions")
public class TestRegressions {
	// https://github.com/Creators-of-Create/Create/issues/9615
	@GameTest(template = "issue9615_efficient_deployers", timeoutTicks = TEN_SECONDS)
	public static void issue9615_efficientDeployers(CreateGameTestHelper helper) {
		final BlockPos lever = new BlockPos(2, 5, 0);
		final BlockPos goal = new BlockPos(1, 3, 4);
		helper.unpowerLever(lever);
		helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.LIME_STAINED_GLASS, goal));
	}

	@GameTest(template = "packager_unpack_into_storage", timeoutTicks = TEN_SECONDS)
	public static void packagerUnpacksInsideTransaction(CreateGameTestHelper helper) {
		BlockPos chestPos = new BlockPos(2, 1, 2);
		BlockPos packagerPos = new BlockPos(2, 2, 2);
		helper.setBlock(chestPos, Blocks.CHEST.defaultBlockState());
		helper.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		PackagerBlockEntity packager =
			helper.getBlockEntity(AllBlockEntityTypes.PACKAGER.get(), packagerPos);

		ItemStack box = PackageItem.containing(List.of(new ItemStack(Items.DIAMOND, 3)));
		try (Transaction t = TransferUtil.openTransaction()) {
			long inserted = packager.inventory.insert(ItemVariant.of(box), 1, t);
			if (inserted != 1)
				helper.fail("Expected package to be accepted, inserted: " + inserted);
			t.commit();
		}

		helper.assertContainerContains(chestPos, new ItemStack(Items.DIAMOND, 3));
		helper.succeed();
	}

	@GameTest(template = "packager_unpack_into_storage", timeoutTicks = TEN_SECONDS)
	public static void repackagerAcceptsPackageInsideTransaction(CreateGameTestHelper helper) {
		BlockPos chestPos = new BlockPos(2, 1, 2);
		BlockPos repackagerPos = new BlockPos(2, 2, 2);
		helper.setBlock(chestPos, Blocks.CHEST.defaultBlockState());
		helper.setBlock(repackagerPos, AllBlocks.REPACKAGER.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		PackagerBlockEntity repackager =
			helper.getBlockEntity(AllBlockEntityTypes.REPACKAGER.get(), repackagerPos);
		repackager.targetInventory.findNewCapability();

		ItemStack box = PackageItem.containing(List.of(new ItemStack(Items.DIAMOND, 1)));
		try (Transaction t = TransferUtil.openTransaction()) {
			long inserted = repackager.inventory.insert(ItemVariant.of(box), 1, t);
			if (inserted != 1)
				helper.fail("Expected repackager to accept the package, inserted: " + inserted);
			t.commit();
		}

		helper.succeed();
	}

	@GameTest(template = "packager_unpack_into_storage", timeoutTicks = TEN_SECONDS)
	public static void packagerExtractionRollsBackOnAbort(CreateGameTestHelper helper) {
		BlockPos packagerPos = new BlockPos(2, 2, 2);
		helper.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		PackagerBlockEntity packager =
			helper.getBlockEntity(AllBlockEntityTypes.PACKAGER.get(), packagerPos);
		ItemStack box = PackageItem.containing(List.of(new ItemStack(Items.DIAMOND, 1)));
		packager.heldBox = box;

		try (Transaction t = TransferUtil.openTransaction()) {
			long extracted = packager.inventory.extract(ItemVariant.of(box), 1, t);
			if (extracted != 1)
				helper.fail("Expected held package to be extracted, extracted: " + extracted);
		}

		if (packager.heldBox.isEmpty() || !ItemStack.isSameItemSameComponents(packager.heldBox, box))
			helper.fail("Aborted transaction removed the packager's held package");
		helper.succeed();
	}

	@GameTest(template = "packager_unpack_into_storage", timeoutTicks = TEN_SECONDS)
	public static void comparatorReadInTransactionCallback(CreateGameTestHelper helper) {
		BlockPos chestPos = new BlockPos(2, 1, 2);
		helper.setBlock(chestPos, Blocks.CHEST.defaultBlockState());
		TransferUtil.insert(helper.itemStorageAt(chestPos), new ItemStack(Items.DIAMOND, 1));

		TransferUtil.commit(t -> {
			TransactionSuccessCallback.register(t, () -> ItemHelper.calcRedstoneFromInventory(helper.itemStorageAt(chestPos)));
			return null;
		});
		helper.succeed();
	}

	@GameTest(template = "packager_unpack_into_storage", timeoutTicks = TEN_SECONDS)
	public static void packagerActivationInTransactionCallback(CreateGameTestHelper helper) {
		BlockPos chestPos = new BlockPos(2, 1, 2);
		BlockPos packagerPos = new BlockPos(2, 2, 2);
		helper.setBlock(chestPos, Blocks.CHEST.defaultBlockState());
		helper.setBlock(packagerPos, AllBlocks.PACKAGER.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		TransferUtil.insert(helper.itemStorageAt(chestPos), new ItemStack(Items.DIAMOND, 1));
		PackagerBlockEntity packager =
			helper.getBlockEntity(AllBlockEntityTypes.PACKAGER.get(), packagerPos);
		packager.targetInventory.findNewCapability();

		TransferUtil.commit(t -> {
			TransactionSuccessCallback.register(t, packager::activate);
			return null;
		});
		helper.succeed();
	}

	@GameTest(template = "storage_tests", timeoutTicks = TEN_SECONDS)
	public static void fluidPipeExposesRenderAttachmentData(CreateGameTestHelper helper) {
		BlockPos eastPipePos = new BlockPos(3, 2, 2);
		BlockPos pipePos = new BlockPos(2, 2, 2);
		helper.setBlock(eastPipePos, AllBlocks.FLUID_PIPE.getDefaultState()
			.setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(Direction.WEST), true));
		helper.setBlock(pipePos, AllBlocks.FLUID_PIPE.getDefaultState()
			.setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(Direction.WEST), true)
			.setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(Direction.EAST), true));
		if (!(helper.getBlockEntity(pipePos) instanceof RenderDataBlockEntity renderData)) {
			helper.fail("Fluid pipe block entity does not expose render attachment data");
			return;
		}
		if (!(renderData.getRenderData() instanceof FluidTransportBehaviour.AttachmentTypes[] attachments)) {
			helper.fail("Fluid pipe render data is not attachment data");
			return;
		}
		if (attachments[Direction.EAST.get3DDataValue()] != FluidTransportBehaviour.AttachmentTypes.CONNECTION) {
			helper.fail("Connected straight pipe did not produce a connection attachment: "
				+ attachments[Direction.EAST.get3DDataValue()]);
			return;
		}

		// Every pipe model wrapper needs render data on its block entity.
		helper.setBlock(new BlockPos(5, 1, 1), AllBlocks.ENCASED_FLUID_PIPE.getDefaultState());
		helper.setBlock(new BlockPos(7, 1, 1), AllBlocks.GLASS_FLUID_PIPE.getDefaultState());
		helper.setBlock(new BlockPos(1, 3, 1), AllBlocks.SMART_FLUID_PIPE.getDefaultState());
		helper.setBlock(new BlockPos(3, 3, 1), AllBlocks.MECHANICAL_PUMP.getDefaultState());
		helper.setBlock(new BlockPos(5, 3, 1), AllBlocks.FLUID_VALVE.getDefaultState());
		BlockPos[] otherPipeEntities = {
			new BlockPos(5, 1, 1),
			new BlockPos(7, 1, 1),
			new BlockPos(1, 3, 1),
			new BlockPos(3, 3, 1),
			new BlockPos(5, 3, 1)
		};
		for (BlockPos pos : otherPipeEntities) {
			if (!(helper.getBlockEntity(pos) instanceof RenderDataBlockEntity pipeData)
				|| !(pipeData.getRenderData() instanceof FluidTransportBehaviour.AttachmentTypes[])) {
				helper.fail("Pipe block entity at " + pos + " does not expose attachment render data");
				return;
			}
		}
		helper.succeed();
	}

	@GameTest(template = "storage_tests", timeoutTicks = TEN_SECONDS)
	public static void storageZeroAmountOperationsAreNoOps(CreateGameTestHelper helper) {
		BlockPos vaultPos = new BlockPos(1, 1, 1);
		helper.setBlock(vaultPos, AllBlocks.ITEM_VAULT.getDefaultState());
		Storage<ItemVariant> vault = helper.itemStorageAt(vaultPos);
		TransferUtil.insert(vault, new ItemStack(Items.DIAMOND, 4));

		BlockPos chutePos = new BlockPos(3, 1, 1);
		helper.setBlock(chutePos, AllBlocks.CHUTE.getDefaultState());
		ChuteBlockEntity chute = helper.getBlockEntity(AllBlockEntityTypes.CHUTE.get(), chutePos);
		chute.setItem(new ItemStack(Items.DIAMOND, 2));
		Storage<ItemVariant> chuteStorage = helper.itemStorageAt(chutePos);

		BlockPos depotPos = new BlockPos(5, 1, 1);
		helper.setBlock(depotPos, AllBlocks.DEPOT.getDefaultState());
		DepotBlockEntity depot = helper.getBlockEntity(AllBlockEntityTypes.DEPOT.get(), depotPos);
		depot.setHeldItem(new ItemStack(Items.DIAMOND, 3));
		Storage<ItemVariant> depotStorage = helper.itemStorageAt(depotPos);

		BlockPos drainPos = new BlockPos(7, 1, 1);
		helper.setBlock(drainPos, AllBlocks.ITEM_DRAIN.getDefaultState());
		ItemDrainBlockEntity drain = helper.getBlockEntity(AllBlockEntityTypes.ITEM_DRAIN.get(), drainPos);
		Storage<ItemVariant> drainStorage = drain.getItemStorage(Direction.NORTH);

		BlockPos basinPos = new BlockPos(1, 3, 1);
		helper.setBlock(basinPos, AllBlocks.BASIN.getDefaultState());
		BasinBlockEntity basin = helper.getBlockEntity(AllBlockEntityTypes.BASIN.get(), basinPos);
		basin.getInputInventory().setStackInSlot(0, new ItemStack(Items.DIAMOND, 2));
		Storage<ItemVariant> basinStorage = basin.getInputInventory();

		try (Transaction t = TransferUtil.openTransaction()) {
			if (vault.insert(ItemVariant.of(Items.DIRT), 0, t) != 0
				|| vault.extract(ItemVariant.of(Items.DIAMOND), 0, t) != 0
				|| chuteStorage.insert(ItemVariant.of(Items.DIRT), 0, t) != 0
				|| chuteStorage.extract(ItemVariant.of(Items.DIAMOND), 0, t) != 0
				|| depotStorage.insert(ItemVariant.of(Items.DIRT), 0, t) != 0
				|| depotStorage.extract(ItemVariant.of(Items.DIAMOND), 0, t) != 0
				|| drainStorage.insert(ItemVariant.of(Items.WATER_BUCKET), 0, t) != 0
				|| basinStorage.insert(ItemVariant.of(Items.DIRT), 0, t) != 0
				|| basinStorage.extract(ItemVariant.of(Items.DIAMOND), 0, t) != 0) {
				helper.fail("Zero-amount storage operation had a nonzero result");
				return;
			}
			t.commit();
		}

		if (helper.getTotalItems(vaultPos) != 4)
			helper.fail("Vault changed on zero-amount operation");
		if (!chute.getItem().is(Items.DIAMOND) || chute.getItem().getCount() != 2)
			helper.fail("Chute changed on zero-amount operation");
		if (!depot.getHeldItem().is(Items.DIAMOND) || depot.getHeldItem().getCount() != 3)
			helper.fail("Depot changed on zero-amount operation");
		if (!drain.getHeldItemStack().isEmpty())
			helper.fail("Item drain accepted an item for a zero-amount insert");
		if (!basin.getInputInventory().getStackInSlot(0).is(Items.DIAMOND)
			|| basin.getInputInventory().getStackInSlot(0).getCount() != 2)
			helper.fail("Basin changed on zero-amount operation");
		helper.succeed();
	}

	@GameTest(template = "storage_tests", timeoutTicks = TEN_SECONDS)
	public static void storageTransactionsRollBackOnAbort(CreateGameTestHelper helper) {
		BlockPos vaultPos = new BlockPos(1, 1, 1);
		helper.setBlock(vaultPos, AllBlocks.ITEM_VAULT.getDefaultState());
		Storage<ItemVariant> vault = helper.itemStorageAt(vaultPos);
		TransferUtil.insert(vault, new ItemStack(Items.DIAMOND, 3));
		try (Transaction t = TransferUtil.openTransaction()) {
			if (vault.extract(ItemVariant.of(Items.DIAMOND), 2, t) != 2) {
				helper.fail("Vault extraction failed");
				return;
			}
		}
		if (helper.getTotalItems(vaultPos) != 3)
			helper.fail("Aborted vault extraction was not rolled back");

		BlockPos depotPos = new BlockPos(3, 1, 1);
		helper.setBlock(depotPos, AllBlocks.DEPOT.getDefaultState());
		DepotBlockEntity depot = helper.getBlockEntity(AllBlockEntityTypes.DEPOT.get(), depotPos);
		depot.setHeldItem(new ItemStack(Items.DIAMOND, 5));
		Storage<ItemVariant> depotStorage = helper.itemStorageAt(depotPos);
		try (Transaction t = TransferUtil.openTransaction()) {
			if (depotStorage.extract(ItemVariant.of(Items.DIAMOND), 2, t) != 2) {
				helper.fail("Depot extraction failed");
				return;
			}
		}
		if (!depot.getHeldItem().is(Items.DIAMOND) || depot.getHeldItem().getCount() != 5)
			helper.fail("Aborted depot extraction was not rolled back");

		BlockPos chutePos = new BlockPos(5, 1, 1);
		helper.setBlock(chutePos, AllBlocks.CHUTE.getDefaultState());
		ChuteBlockEntity chute = helper.getBlockEntity(AllBlockEntityTypes.CHUTE.get(), chutePos);
		Storage<ItemVariant> chuteStorage = helper.itemStorageAt(chutePos);
		try (Transaction t = TransferUtil.openTransaction()) {
			if (chuteStorage.insert(ItemVariant.of(Items.GOLD_INGOT), 2, t) != 2) {
				helper.fail("Chute insertion failed");
				return;
			}
		}
		if (!chute.getItem().isEmpty())
			helper.fail("Aborted chute insertion was not rolled back");
		chute.setItem(new ItemStack(Items.IRON_INGOT, 3));
		try (Transaction t = TransferUtil.openTransaction()) {
			if (chuteStorage.extract(ItemVariant.of(Items.IRON_INGOT), 2, t) != 2) {
				helper.fail("Chute extraction failed");
				return;
			}
		}
		if (!chute.getItem().is(Items.IRON_INGOT) || chute.getItem().getCount() != 3)
			helper.fail("Aborted chute extraction was not rolled back");
		helper.succeed();
	}

	@GameTest(template = "storage_tests", timeoutTicks = TEN_SECONDS)
	public static void basinFailedOutputDoesNotPartlyCommit(CreateGameTestHelper helper) {
		BlockPos basinPos = new BlockPos(3, 3, 1);
		helper.setBlock(basinPos, AllBlocks.BASIN.getDefaultState()
			.setValue(BasinBlock.FACING, Direction.DOWN));
		BasinBlockEntity basin = helper.getBlockEntity(AllBlockEntityTypes.BASIN.get(), basinPos);
		var output = basin.getOutputInventory();
		for (int i = 0; i < output.getSlotCount() - 1; i++)
			output.setStackInSlot(i, new ItemStack(Items.DIRT, 64));
		int lastSlot = output.getSlotCount() - 1;
		output.setStackInSlot(lastSlot, new ItemStack(Items.DIAMOND, 48));

		try (Transaction t = TransferUtil.openTransaction()) {
			if (basin.acceptOutputs(List.of(new ItemStack(Items.DIAMOND, 32)), List.of(), t)) {
				helper.fail("Basin unexpectedly accepted more diamonds than fit");
				return;
			}
			t.commit();
		}

		ItemStack remaining = output.getStackInSlot(lastSlot);
		if (!remaining.is(Items.DIAMOND) || remaining.getCount() != 48) {
			helper.fail("Failed basin output partially committed: " + remaining);
			return;
		}
		helper.succeed();
	}

	@GameTest(template = "storage_tests", timeoutTicks = TEN_SECONDS)
	public static void fluidTankTransactionsRollBackOnAbort(CreateGameTestHelper helper) {
		BlockPos tankPos = new BlockPos(3, 3, 3);
		helper.setBlock(tankPos, AllBlocks.FLUID_TANK.getDefaultState());
		Storage<FluidVariant> tank = helper.fluidStorageAt(tankPos);
		FluidVariant water = TransferUtil.fluidVariantOf(Fluids.WATER);
		long bucket = FluidConstants.BUCKET;

		try (Transaction t = TransferUtil.openTransaction()) {
			if (tank.insert(water, bucket, t) != bucket) {
				helper.fail("Fluid tank insert failed");
				return;
			}
		}
		if (helper.getTankContents(tankPos).getAmount() != 0)
			helper.fail("Aborted fluid tank insertion was not rolled back");

		try (Transaction t = TransferUtil.openTransaction()) {
			if (tank.insert(water, bucket, t) != bucket) {
				helper.fail("Fluid tank insert failed");
				return;
			}
			t.commit();
		}
		if (helper.getTankContents(tankPos).getAmount() != bucket)
			helper.fail("Fluid tank insertion did not commit");

		try (Transaction t = TransferUtil.openTransaction()) {
			if (tank.extract(water, bucket / 2, t) != bucket / 2) {
				helper.fail("Fluid tank extraction failed");
				return;
			}
		}
		if (helper.getTankContents(tankPos).getAmount() != bucket)
			helper.fail("Aborted fluid tank extraction was not rolled back");
		helper.succeed();
	}

	// Tests to make sure items don't go under funnels when an inventory is full
	// https://github.com/Creators-of-Create/Create/issues/9334
	@GameTest(template = "issue9334_belt_funnel_interactions", timeoutTicks = TEN_SECONDS)
	public static void issue9334_beltFunnelInteractions(CreateGameTestHelper helper) {
		BlockPos lever = new BlockPos(6, 3, 1);

		BlockPos[] startBarrels = CreateGameTestHelper.rowAlongAxis(Axis.X, new BlockPos(1, 3, 1), 6, 2);
		BlockPos[] startBelts = CreateGameTestHelper.rowAlongAxis(Axis.X, new BlockPos(1, 2, 2), 6, 2);
		BlockPos[] endStorages = CreateGameTestHelper.rowAlongAxis(Axis.X, new BlockPos(3, 3, 5), 4, 2);

		helper.unpowerLever(lever);
		helper.succeedWhen(() -> {
			helper.assertItemEntityNotPresent(Items.DIAMOND);

			for (BlockPos storage : endStorages) {
				helper.assertContainerContains(storage, Items.DIAMOND);
			}

			for (BlockPos barrel : startBarrels) {
				Object2LongMap<Item> items = helper.getItemContent(barrel);
				helper.assertValueEqual(
					(int) items.getOrDefault(Items.DIAMOND, -1),
					64 * 5,
					"amount of items left in initial storage"
				);
			}

			for (BlockPos belt : startBelts) {
				helper.assertContainerContains(belt, Items.DIAMOND);
			}
		});
	}
}
