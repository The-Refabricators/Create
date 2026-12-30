package com.simibubi.create.foundation.mixin.client;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllMapDecorationTypes;
import com.simibubi.create.foundation.map.StationMapDecorationRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.MapDecorationTextureManager;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

@Mixin(targets = "net.minecraft.client.gui.MapRenderer$MapInstance")
public abstract class MapInstanceMixin {
	@Shadow
	private MapItemSavedData data;

	@Unique
	private static boolean create$isStationDecoration(MapDecoration decoration) {
		return decoration.type().value() == AllMapDecorationTypes.STATION_MAP_DECORATION.value();
	}

	@Redirect(
		method = "draw(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ZI)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;getDecorations()Ljava/lang/Iterable;"
		)
	)
	private Iterable<MapDecoration> create$filterStationDecorations(MapItemSavedData mapData) {
		Iterable<MapDecoration> decorations = mapData.getDecorations();
		return () -> new Iterator<>() {
			private final Iterator<MapDecoration> delegate = decorations.iterator();
			private MapDecoration next;
			private boolean hasNext;

			private void create$advance() {
				while (delegate.hasNext()) {
					MapDecoration decoration = delegate.next();
					if (!create$isStationDecoration(decoration)) {
						next = decoration;
						hasNext = true;
						return;
					}
				}
				hasNext = false;
			}

			@Override
			public boolean hasNext() {
				if (!hasNext)
					create$advance();
				return hasNext;
			}

			@Override
			public MapDecoration next() {
				if (!hasNext())
					throw new NoSuchElementException();
				MapDecoration decoration = next;
				hasNext = false;
				return decoration;
			}
		};
	}

	@Inject(
		method = "draw(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ZI)V",
		at = @At("TAIL")
	)
	private void create$renderStationDecorations(PoseStack poseStack, MultiBufferSource bufferSource, boolean inItemFrame,
		int packedLight, CallbackInfo ci) {
		MapDecorationTextureManager textures = Minecraft.getInstance().getMapDecorationTextures();
		int index = 0;
		for (MapDecoration decoration : data.getDecorations()) {
			if (inItemFrame && !decoration.renderOnFrame())
				continue;
			if (create$isStationDecoration(decoration))
				StationMapDecorationRenderer.INSTANCE.render(decoration, poseStack, bufferSource, data, textures,
					inItemFrame, packedLight, index);
			index++;
		}
	}
}
