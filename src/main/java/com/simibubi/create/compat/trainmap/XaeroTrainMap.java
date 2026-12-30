package com.simibubi.create.compat.trainmap;

import java.lang.reflect.Field;
import java.util.List;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import com.simibubi.create.foundation.mixin.compat.xaeros.XaeroFullscreenMapAccessor;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class XaeroTrainMap {
	private static final String GUI_MAP_CLASS = "xaero.map.gui.GuiMap";
	private static final String SCREEN_BASE_CLASS = "xaero.lib.client.gui.ScreenBase";

	private static boolean requesting;
	private static ResourceKey<Level> renderedDimension;
	private static boolean encounteredException = false;

	public static void tick() {
		if (!AllConfigs.client().showTrainMapOverlay.get() || !isMapOpen(Minecraft.getInstance().screen)) {
			if (requesting)
				TrainMapSyncClient.stopRequesting();
			requesting = false;
			return;
		}
		TrainMapManager.tick();
		requesting = true;
		TrainMapSyncClient.requestData();
	}

	public static boolean mouseClick(Screen screen, int mouseX, int mouseY) {
		if (encounteredException)
			return false;
		if (!isMapOpen(screen))
			return false;

		return TrainMapManager.handleToggleWidgetClick(mouseX, mouseY, 3, 30);
	}

	// Called by XaeroFullscreenMapMixin, guarded by try-catch
	public static void onRender(GuiGraphics graphics, Object screen, int mX, int mY, float pt) {
		XaeroFullscreenMapAccessor accessor = (XaeroFullscreenMapAccessor) screen;
		double x = accessor.create$getCameraX();
		double z = accessor.create$getCameraZ();
		double mapScale = accessor.create$getScale();
		var mapProcessor = accessor.create$getMapProcessor();
		if (mapProcessor != null && mapProcessor.getMapWorld() != null) {
			var dimension = mapProcessor.getMapWorld().getCurrentDimension();
			if (dimension != null)
				renderedDimension = dimension.getDimId();
		}

		Screen xaeroScreen = (Screen) screen;
		if (!AllConfigs.client().showTrainMapOverlay.get()) {
			renderToggleWidgetAndTooltip(graphics, xaeroScreen, mX, mY);
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		Window window = mc.getWindow();

		double guiScale = (double) window.getScreenWidth() / window.getGuiScaledWidth();
		double interfaceScale = (double) window.getWidth() / window.getScreenWidth();
		double scale = mapScale / guiScale / interfaceScale;

		PoseStack pose = graphics.pose();
		pose.pushPose();

		pose.translate(xaeroScreen.width / 2.0f, xaeroScreen.height / 2.0f, 0);
		pose.scale((float) scale, (float) scale, 1);
		pose.translate(-x, -z, 0);

		float mouseX = mX - xaeroScreen.width / 2.0f;
		float mouseY = mY - xaeroScreen.height / 2.0f;
		mouseX /= scale;
		mouseY /= scale;
		mouseX += x;
		mouseY += z;

		Rect2i bounds =
			new Rect2i(Mth.floor(-xaeroScreen.width / 2.0f / scale + x), Mth.floor(-xaeroScreen.height / 2.0f / scale + z),
				Mth.floor(xaeroScreen.width / scale), Mth.floor(xaeroScreen.height / scale));

		List<FormattedText> tooltip =
			TrainMapManager.renderAndPick(graphics, Mth.floor(mouseX), Mth.floor(mouseY), false, bounds);

		pose.popPose();

		if (!renderToggleWidgetAndTooltip(graphics, xaeroScreen, mX, mY) && tooltip != null)
			RemovedGuiUtils.drawHoveringText(graphics, tooltip, mX, mY, xaeroScreen.width, xaeroScreen.height, 256, mc.font);
	}

	private static boolean renderToggleWidgetAndTooltip(GuiGraphics graphics, Screen screen, int mouseX,
		int mouseY) {
		TrainMapManager.renderToggleWidget(graphics, 3, 30);
		if (!TrainMapManager.isToggleWidgetHovered(mouseX, mouseY, 3, 30))
			return false;

		RemovedGuiUtils.drawHoveringText(graphics, List.of(CreateLang.translate("train_map.toggle")
			.component()), mouseX, mouseY + 20, screen.width, screen.height, 256, Minecraft.getInstance().font);
		return true;
	}

	public static ResourceKey<Level> getRenderedDimension() {
		return renderedDimension;
	}

	public static boolean isMapOpen(Screen screen) {
		if (screen == null || encounteredException)
			return false;

		try {
			Class<?> guiMap = Class.forName(GUI_MAP_CLASS);
			if (guiMap.isInstance(screen))
				return true;

			Class<?> screenBase = Class.forName(SCREEN_BASE_CLASS);
			if (!screenBase.isInstance(screen))
				return false;

			Field parentField = screenBase.getField("parent");
			Object parent = parentField.get(screen);
			return guiMap.isInstance(parent);
		} catch (Throwable e) {
			Create.LOGGER.error("Failed to check if Xaero's World Map was open for train map integration:", e);
			encounteredException = true;
			return false;
		}
	}
}
