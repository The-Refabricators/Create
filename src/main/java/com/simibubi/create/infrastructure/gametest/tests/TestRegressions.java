package com.simibubi.create.infrastructure.gametest.tests;

import static com.simibubi.create.infrastructure.gametest.CreateGameTestHelper.TEN_SECONDS;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.fabric.transfer.TransactionSuccessCallback;
import com.simibubi.create.infrastructure.fabric.transfer.TransferUtil;
import com.simibubi.create.infrastructure.gametest.CreateGameTestHelper;
import com.simibubi.create.infrastructure.gametest.GameTestGroup;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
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
