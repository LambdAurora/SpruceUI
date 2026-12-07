/*
 * Copyright © 2025 LambdAurora <email@lambdaurora.dev>
 *
 * This file is part of SpruceUI.
 *
 * Licensed under the MIT license. For more information,
 * see the LICENSE file.
 */

package dev.lambdaurora.spruceui.render;

import com.mojang.blaze3d.platform.cursor.CursorType;
import dev.lambdaurora.spruceui.impl.GuiGraphicsAccessor;
import dev.lambdaurora.spruceui.render.state.ColoredRectangleRenderState;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

/**
 * Represents a wrapper around {@link GuiGraphicsExtractor} with extra features.
 *
 * @author LambdAurora
 * @version 13.0.0
 * @since 8.0.0
 */
public final class SpruceGuiGraphics {
	private final GuiGraphicsExtractor wrapped;

	public SpruceGuiGraphics(GuiGraphicsExtractor graphics) {
		this.wrapped = graphics;
	}

	public static SpruceGuiGraphics of(GuiGraphicsExtractor graphics) {
		return ((GuiGraphicsAccessor) graphics).spruceui$spruced();
	}

	/**
	 * {@return the wrapped vanilla GUI graphics object}
	 */
	public GuiGraphicsExtractor vanilla() {
		return this.wrapped;
	}

	private GuiGraphicsAccessor accessor() {
		return (GuiGraphicsAccessor) this.wrapped;
	}

	public int guiWidth() {
		return this.wrapped.guiWidth();
	}

	public int guiHeight() {
		return this.wrapped.guiHeight();
	}

	/// {@return the mouse cursor X-coordinate}
	/// @see GuiGraphicsExtractor#mouseX()
	public int mouseX() {
		return this.wrapped.mouseX();
	}

	/// {@return the mouse cursor Y-coordinate}
	/// @see GuiGraphicsExtractor#mouseY()
	public int mouseY() {
		return this.wrapped.mouseY();
	}

	/// {@return the tick delta}
	/// @see GuiGraphicsExtractor#partialTicks()
	public float tickDelta() {
		return this.wrapped.partialTicks();
	}

	public Matrix3x2fStack pose() {
		return this.wrapped.pose();
	}

	/**
	 * Enables the scissor area at the given coordinates.
	 *
	 * @param startX the start X-coordinate of the scissor area
	 * @param startY the start Y-coordinate of the scissor area
	 * @param endX the end X-coordinate of the scissor area
	 * @param endY the end Y-coordinate of the scissor area
	 * @see #disableScissor()
	 * @see #containsPointInScissor(int, int)
	 * @see GuiGraphicsExtractor#enableScissor(int, int, int, int)
	 */
	public void enableScissor(int startX, int startY, int endX, int endY) {
		this.wrapped.enableScissor(startX, startY, endX, endY);
	}

	/**
	 * Disables the scissor area.
	 *
	 * @see #enableScissor(int, int, int, int)
	 * @see #containsPointInScissor(int, int)
	 * @see GuiGraphicsExtractor#disableScissor()
	 */
	public void disableScissor() {
		this.wrapped.disableScissor();
	}

	/**
	 * {@return {@code true} if the given point is contained within the scissor area, or {@code false} otherwise}
	 *
	 * @param x the X-coordinate to check
	 * @param y the Y-coordinate to check
	 * @see #enableScissor(int, int, int, int)
	 * @see #disableScissor()
	 * @see GuiGraphicsExtractor#containsPointInScissor(int, int)
	 */
	public boolean containsPointInScissor(int x, int y) {
		return this.wrapped.containsPointInScissor(x, y);
	}

	/**
	 * Fills a given area with the given color.
	 *
	 * @param startX the start X-coordinate
	 * @param startY the start Y-coordinate
	 * @param endX the end X-coordinate
	 * @param endY the end Y-coordinate
	 * @param color the ARGB color
	 * @see #fill(GuiPipeline, int, int, int, int, int)
	 */
	public void fill(int startX, int startY, int endX, int endY, int color) {
		this.fill(GuiPipeline.DEFAULT, startX, startY, endX, endY, color);
	}

	/**
	 * Fills a given area with the given color.
	 *
	 * @param pipeline the render pipeline to use
	 * @param startX the start X-coordinate
	 * @param startY the start Y-coordinate
	 * @param endX the end X-coordinate
	 * @param endY the end Y-coordinate
	 * @param color the ARGB color
	 * @see #fill(int, int, int, int, int)
	 */
	public void fill(GuiPipeline pipeline, int startX, int startY, int endX, int endY, int color) {
		if (startX < endX) {
			int i = startX;
			startX = endX;
			endX = i;
		}

		if (startY < endY) {
			int i = startY;
			startY = endY;
			endY = i;
		}

		this.submitColoredRectangle(
				pipeline, TextureSetup.noTexture(),
				startX, startY, endX, endY,
				color, null, null, null
		);
	}

	public void fillGradient(
			int startX, int startY, int endX, int endY,
			int colorTopLeft, int colorTopRight, int colorBottomRight, int colorBottomLeft
	) {
		this.fillGradient(
				GuiPipeline.DEFAULT,
				startX, startY, endX, endY,
				colorTopLeft, colorTopRight, colorBottomRight, colorBottomLeft
		);
	}

	public void fillGradient(
			GuiPipeline pipeline,
			int startX, int startY, int endX, int endY,
			int colorTopLeft, int colorTopRight, int colorBottomRight, int colorBottomLeft
	) {
		if (startX > endX) {
			int i = startX;
			startX = endX;
			endX = i;
		}

		if (startY > endY) {
			int i = startY;
			startY = endY;
			endY = i;
		}

		this.submitColoredRectangle(
				pipeline, TextureSetup.noTexture(),
				startX, startY, endX, endY,
				colorTopLeft, colorTopRight, colorBottomRight, colorBottomLeft
		);
	}

	private void submitColoredRectangle(
			GuiPipeline pipeline, TextureSetup textureSetup, int startX, int startY, int endX, int endY,
			int colorTopLeft, @Nullable Integer colorTopRight, @Nullable Integer colorBottomRight, @Nullable Integer colorBottomLeft
	) {
		this.addGuiElement(
				new ColoredRectangleRenderState(
						pipeline, textureSetup, new Matrix3x2f(this.pose()),
						startX, startY, endX, endY,
						colorTopLeft, colorTopRight != null ? colorTopRight : colorTopLeft,
						colorBottomRight != null ? colorBottomRight : colorTopLeft,
						colorBottomLeft != null ? colorBottomLeft : colorTopLeft,
						this.accessor().spruceui$getScissorStack().peek()
				)
		);
	}

	public void blitSprite(
			GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height
	) {
		this.wrapped.blitSprite(pipeline, sprite, x, y, width, height);
	}

	public void blitSprite(
			GuiPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color
	) {
		this.wrapped.blitSprite(pipeline, sprite, x, y, width, height, color);
	}

	public void blit(
			GuiPipeline pipeline, Identifier texture,
			int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight
	) {
		this.wrapped.blit(pipeline, texture, x, y, u, v, width, height, width, height, textureWidth, textureHeight);
	}

	public void text(
			Font font, String text, int x, int y, int color, boolean shadow
	) {
		this.wrapped.text(font, text, x, y, color, shadow);
	}

	public void text(
			Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow
	) {
		this.wrapped.text(font, text, x, y, color, shadow);
	}

	public void text(
			Font font, Component text, int x, int y, int color, boolean shadow
	) {
		this.wrapped.text(font, text, x, y, color, shadow);
	}

	public void shadowedText(
			Font font, String text, int x, int y, int color
	) {
		this.text(font, text, x, y, color, true);
	}

	public void shadowedText(
			Font font, FormattedCharSequence text, int x, int y, int color
	) {
		this.text(font, text, x, y, color, true);
	}

	public void shadowedText(
			Font font, Component text, int x, int y, int color
	) {
		this.text(font, text, x, y, color, true);
	}

	public void centeredShadowedText(
			Font font, FormattedCharSequence text, int centerX, int y, int color
	) {
		this.wrapped.centeredText(font, text, centerX, y, color);
	}

	public void centeredShadowedText(
			Font font, Component text, int centerX, int y, int color
	) {
		this.wrapped.centeredText(font, text, centerX, y, color);
	}

	public ActiveTextCollector textRenderer(float alpha, GuiGraphicsExtractor.HoveredTextEffects hoveredTextEffects) {
		var collector = this.wrapped.textRenderer(hoveredTextEffects);
		collector.defaultParameters(this.createDefaultTextParameters(alpha));
		return collector;
	}

	private ActiveTextCollector.Parameters createDefaultTextParameters(float alpha) {
		return new ActiveTextCollector.Parameters(new Matrix3x2f(this.wrapped.pose()), alpha, this.accessor().spruceui$getScissorStack().peek());
	}

	public void addGuiElement(GuiElementRenderState state) {
		this.accessor().spruceui$getGuiRenderState().addGuiElement(state);
	}

	public void requestCursor(CursorType pendingCursor) {
		this.wrapped.requestCursor(pendingCursor);
	}
}
