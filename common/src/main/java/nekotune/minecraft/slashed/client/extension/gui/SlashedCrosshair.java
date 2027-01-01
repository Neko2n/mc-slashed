package nekotune.minecraft.slashed.client.extension.gui;

import java.util.Objects;

import javax.annotation.Nullable;

import org.joml.Matrix4fStack;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;

import nekotune.minecraft.slashed.mixin.minecraft.client.GuiAccessor;
import nekotune.minecraft.slashed.client.definition.GuiSprite;
import nekotune.minecraft.slashed.client.extension.gui.SlashedCrosshair.CrosshairSprites.AttackIndicatorSprites;
import nekotune.minecraft.slashed.client.extension.gui.SlashedCrosshair.CrosshairSprites.BlockIndicatorSprites;
import nekotune.minecraft.slashed.client.logic.player.ClientAttackTargetLogic;
import nekotune.minecraft.slashed.client.logic.player.ClientMiningLogic;
import nekotune.minecraft.slashed.common.Slashed;
import nekotune.minecraft.slashed.common.core.definition.WeaponCapability;
import nekotune.minecraft.slashed.common.core.definition.WeaponType;
import nekotune.minecraft.slashed.common.core.extension.SlashedItem_;
import nekotune.minecraft.slashed.common.core.extension.player.SlashedPlayer_;
import nekotune.minecraft.slashed.common.core.extension.player.PlayerHand.Swing;
import net.minecraft.SharedConstants;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Custom crosshair override for {@link Slashed}
 * 
 * @see SlashedGui_
 */
public class SlashedCrosshair {

    protected final Minecraft minecraft;
    protected final Gui gui;
    protected float flashIntensity = 0f;
    private @Nullable Swing.Type lastSwingTypeBeforeCooldown = null;

    public SlashedCrosshair(final Minecraft minecraft, final Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
    }

    /**
     * @return The crosshair's sprites
     */
    protected CrosshairSprites sprites() {
        return CrosshairSprites.DEFAULT;
    }

    /**
     * Flashes the attack indicator.
     * Used to give attack feedback for LIGHT-type weapons.
     * Only visible while holding out a LIGHT-type weapon.
     */
    public void flashAttackIndicator() {
        flashIntensity = 1f;
    }

    /**
     * Renders the crosshair to the GUI.
     * Derived from {@link Gui#renderCrosshair}
     * 
     * @param guiGraphics  The GUI graphics instance to render to
     * @param deltaTracker DeltaTracker
     */
    public final void render(final GuiGraphics guiGraphics,
            final DeltaTracker deltaTracker) {
        final LocalPlayer localPlayer = Objects.requireNonNull(this.minecraft.player);
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            if (Objects.requireNonNull(this.minecraft.gameMode).getPlayerMode() != GameType.SPECTATOR
                    || ((GuiAccessor) this.gui)
                            .slashed$invokeCanRenderCrosshairForSpectator(
                                    this.minecraft.hitResult)) {
                RenderSystem.enableBlend();
                if (this.gui.getDebugOverlay().showDebugScreen()
                        && !localPlayer.isReducedDebugInfo()
                        && !this.minecraft.options.reducedDebugInfo().get()) {
                    final Camera camera = this.minecraft.gameRenderer.getMainCamera();
                    final Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
                    matrix4fStack.pushMatrix();
                    matrix4fStack.mul(guiGraphics.pose().last().pose());
                    matrix4fStack.translate((float) (guiGraphics.guiWidth() / 2),
                            (float) (guiGraphics.guiHeight() / 2),
                            0.0F);
                    matrix4fStack.rotateX(-camera.getXRot() * (float) (Math.PI / 180.0));
                    matrix4fStack.rotateY(camera.getYRot() * (float) (Math.PI / 180.0));
                    matrix4fStack.scale(-1.0F, -1.0F, -1.0F);
                    RenderSystem.applyModelViewMatrix();
                    RenderSystem.renderCrosshair(10);
                    matrix4fStack.popMatrix();
                    RenderSystem.applyModelViewMatrix();
                } else {
                    renderCrosshair(guiGraphics, deltaTracker);
                    if (this.minecraft.options.attackIndicator()
                            .get() == AttackIndicatorStatus.CROSSHAIR) {
                        renderAttackIndicator(guiGraphics, deltaTracker);
                    }
                    renderBlockIndicator(guiGraphics, deltaTracker);
                }
                RenderSystem.disableBlend();
            }
        }
    }

    /**
     * Renders the crosshair to the GUI.
     * Derived from {@link Gui#renderCrosshair}
     * 
     * @param guiGraphics  The GUI graphics instance to render to
     * @param deltaTracker DeltaTracker
     */
    protected void renderCrosshair(final GuiGraphics guiGraphics,
            final DeltaTracker deltaTracker) {
        final LocalPlayer localPlayer = Objects.requireNonNull(this.minecraft.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(localPlayer);
        if (localPlayer.isBlocking() && !slashedPlayer.blockingState.isWeak())
            return;
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        guiGraphics.blitSprite(this.sprites().crosshair(), (guiGraphics.guiWidth() - 15) / 2,
                (guiGraphics.guiHeight() - 15) / 2, 15, 15);
        RenderSystem.defaultBlendFunc();
    }

    /**
     * Renders the crosshair's attack indicator to the GUI.
     * Derived from {@link Gui#renderCrosshair}
     * 
     * @param guiGraphics  The GUI graphics instance to render to
     * @param deltaTracker DeltaTracker
     */
    protected void renderAttackIndicator(final GuiGraphics guiGraphics,
            final DeltaTracker deltaTracker) {
        final LocalPlayer localPlayer = Objects.requireNonNull(this.minecraft.player);
        if (localPlayer.isUsingItem())
            return;

        final float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(true);

        // Inverted colors blend function, matching the crosshair
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);

        final float deltaTime = deltaTracker.getRealtimeDeltaTicks() / SharedConstants.TICKS_PER_SECOND;
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(localPlayer);
        final float equipProgress = Math.min(
                slashedPlayer.mainhand.getEquipProgress(partialTicks),
                slashedPlayer.offhand.getEquipProgress(partialTicks));
        final float attackRecovery = Math.min(
                slashedPlayer.mainhand.getSwingRecovery(partialTicks),
                slashedPlayer.offhand.getSwingRecovery(partialTicks));
        final float attackStrengthScale = Math.min(equipProgress, attackRecovery);
        final float swingCharge = slashedPlayer.attackCharge.getSwingCharge(partialTicks);
        final float heavyCharge = slashedPlayer.attackCharge.getHeavyCharge(partialTicks);
        final ItemStack mainhandStack = slashedPlayer.mainhand.getItemInHand();
        final Item mainhandItem = mainhandStack.getItem();
        final @Nullable WeaponType mainhandWeapon = SlashedItem_.get(mainhandItem).asWeapon();
        final boolean spamMode;
        final boolean hasHeat;
        final boolean chargeRequired;
        if (mainhandWeapon != null) {
            spamMode = mainhandWeapon.swingCooldown() == 0f;
            hasHeat = mainhandWeapon.capabilities().contains(WeaponCapability.HEAT);
            chargeRequired = mainhandWeapon.attack().charge() > 0f;
        } else {
            spamMode = false;
            hasHeat = false;
            chargeRequired = false;
        }

        // Spam weapon "flash" feedback
        if (spamMode) {
            flashIntensity = Math.max(0f, flashIntensity - deltaTime * 4f);
        } else {
            flashIntensity = 0f;
        }

        final @Nullable Entity picked;
        final @Nullable HitResult hit = ClientAttackTargetLogic.get();
        if (hit != null && hit.getType() == HitResult.Type.ENTITY
                && hit instanceof final EntityHitResult entityHit) {
            picked = entityHit.getEntity();
        } else {
            picked = this.minecraft.crosshairPickEntity;
        }
        final boolean hasPickedEntity = picked != null
                && picked instanceof LivingEntity
                && picked.isAlive();

        // Mining indicator if you're looking at a block
        final @Nullable Tool mainhandTool = mainhandStack.get(DataComponents.TOOL);
        final boolean hasCorrectToolForDrops;
        final boolean hasOptimalTool;
        final boolean targetingBlock;
        if (!hasPickedEntity && hit != null
                && hit.getType() == HitResult.Type.BLOCK
                && hit instanceof final BlockHitResult blockHit) {
            final BlockPos blockPos = blockHit.getBlockPos();
            final BlockState blockState = localPlayer.level().getBlockState(blockPos);
            hasCorrectToolForDrops = localPlayer.hasCorrectToolForDrops(blockState)
                    && !localPlayer.isCreative();
            hasOptimalTool = mainhandTool != null
                    && mainhandTool.getMiningSpeed(blockState) > mainhandTool.defaultMiningSpeed();
            targetingBlock = true;
        } else {
            hasCorrectToolForDrops = false;
            hasOptimalTool = false;
            targetingBlock = false;
        }
        final Swing.Type lastSwingType = slashedPlayer.getLastSwingHand().lastSwingType();
        if (attackRecovery >= 1f) {
            this.lastSwingTypeBeforeCooldown = null;
        } else {
            if (this.lastSwingTypeBeforeCooldown == null)
                this.lastSwingTypeBeforeCooldown = lastSwingType;
        }
        final boolean useMiningIndicator = switch (this.lastSwingTypeBeforeCooldown) {
            case ATTACK -> false;
            case DIG -> true;
            case null -> !hasPickedEntity
                    && (hasOptimalTool
                            || (targetingBlock
                                    && (slashedPlayer.attackCharge.isCharging()
                                            || (mainhandWeapon != null
                                                    && mainhandWeapon
                                                            .attack().charge() > 0f
                                                    && swingCharge > 0f))));
        };
        final AttackIndicatorSprites sprites = useMiningIndicator
                ? this.sprites().mineIndicator()
                : this.sprites().attackIndicator();

        // Render a plus symbol when you should take an action
        boolean renderThePlus = attackStrengthScale >= 1.0F
                && (!chargeRequired || slashedPlayer.attackCharge.shouldSwing());
        if (useMiningIndicator) {
            renderThePlus &= hasCorrectToolForDrops;
        } else {
            renderThePlus &= hasPickedEntity
                    && (localPlayer.getCurrentItemAttackStrengthDelay() > 5.0F
                            || spamMode);
        }

        // Actually render the attack indicator
        final boolean isRendered = renderThePlus
                || (!chargeRequired && hasOptimalTool)
                || (attackRecovery < 1f
                        && (lastSwingType == Swing.Type.ATTACK
                                || !ClientMiningLogic.UseVanillaMining.get()))
                || equipProgress < 1f
                || (spamMode && flashIntensity > 0f)
                || (chargeRequired && swingCharge > 0f)
                || heavyCharge > 0f;
        if (isRendered) {
            final float fillAmount;
            if (spamMode) {
                fillAmount = flashIntensity;
            } else {
                if (slashedPlayer.attackCharge.isCharging()
                        || (chargeRequired && swingCharge > 0f)) {
                    fillAmount = Math.min(attackStrengthScale, swingCharge * swingCharge);
                } else {
                    fillAmount = attackStrengthScale;
                }
            }

            // Attack charge
            final float outlineAmount;
            if (slashedPlayer.attackCharge.shouldSwing()) {
                outlineAmount = heavyCharge * heavyCharge * heavyCharge;
            } else {
                outlineAmount = 0f;
            }

            this.blitAttackIndicator(guiGraphics, sprites, fillAmount, outlineAmount,
                    fillAmount < 1f, renderThePlus, useMiningIndicator);

            // Reset render state
            guiGraphics.flush();
            RenderSystem.defaultBlendFunc();

            // Apply a color filter to the indicator as the player's heat increases
            if (hasHeat) {
                guiGraphics.setColor(1f, 0.2f, 0.2f, slashedPlayer.attackHeat.get() * 0.5f);
                this.blitAttackIndicator(guiGraphics, sprites, fillAmount, outlineAmount,
                        false, false, useMiningIndicator);
            }
        }

        // Reset render state
        guiGraphics.flush();
        guiGraphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.defaultBlendFunc();
    }

    private void blitAttackIndicator(final GuiGraphics guiGraphics,
            final AttackIndicatorSprites sprites,
            final float fillAmount, final float outlineAmount,
            final boolean renderBackground, final boolean renderThePlus,
            final boolean fillVertically) {

        final int y = guiGraphics.guiHeight() / 2 - 7 + 16;

        final int bgWidth = sprites.background().width();
        final int bgHeight = sprites.background().height();
        final int bgX = (guiGraphics.guiWidth() - bgWidth) / 2;

        final int fullWidth = sprites.full().width();
        final int fullHeight = sprites.full().height();
        final int fullX = (guiGraphics.guiWidth() - fullWidth) / 2;

        final int outlineWidth = sprites.outline().width();
        final int outlineHeight = sprites.outline().height();
        final int outlineX = (guiGraphics.guiWidth() - outlineWidth) / 2;

        // Blit the "+" part of the indicator
        final int plusWidth = sprites.plus().width();
        final int plusHeight = sprites.plus().height();
        final int plusX = (guiGraphics.guiWidth() - sprites.plus().width()) / 2;
        if (renderThePlus)
            guiGraphics.blitSprite(sprites.plus().location(), plusX, y, plusWidth, plusHeight);

        // Blit the unfilled indicator background
        if (renderBackground)
            guiGraphics.blitSprite(sprites.background().location(), bgX, y, bgWidth, bgHeight);

        // Blit the indicator's fill/progress
        {
            final int uWidth = fillVertically
                    ? fullWidth
                    : Math.clamp((int) (fillAmount * (fullWidth + 1f)), 0, fullWidth);
            final int vHeight = fillVertically
                    ? Math.clamp((int) (fillAmount * (fullHeight + 1f)), 0, fullHeight)
                    : fullHeight;
            final int vOffset = fullHeight - vHeight;
            guiGraphics.blitSprite(sprites.full().location(), fullWidth, fullHeight, 0, vOffset,
                    fullX, y + vOffset, uWidth, vHeight);
        }

        // Blit the indicator's outline
        {
            final int uWidth = fillVertically
                    ? outlineWidth
                    : Math.clamp((int) (outlineAmount * (outlineWidth + 1f)), 0, outlineWidth);
            final int vHeight = fillVertically
                    ? Math.clamp((int) (outlineAmount * (outlineHeight + 1f)), 0, outlineHeight)
                    : outlineHeight;
            final int vOffset = outlineHeight - vHeight;
            guiGraphics.blitSprite(sprites.outline().location(), outlineWidth, outlineHeight, 0, vOffset,
                    outlineX, y + vOffset - 1, uWidth, vHeight);
        }
    }

    /**
     * Renders the crosshair's blocking indicator to the GUI.
     * 
     * @param guiGraphics  The GUI graphics instance to render to
     * @param deltaTracker DeltaTracker
     */
    protected void renderBlockIndicator(final GuiGraphics guiGraphics,
            final DeltaTracker deltaTracker) {
        final LocalPlayer localPlayer = Objects.requireNonNull(this.minecraft.player);
        final SlashedPlayer_ slashedPlayer = SlashedPlayer_.get(localPlayer);
        if (!localPlayer.isBlocking() || slashedPlayer.blockingState.isWeak())
            return;

        // Inverted colors blend function, matching the crosshair
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);

        final float blockingStrength = slashedPlayer.blockingState.getBlockingStrength();
        final BlockIndicatorSprites sprites = this.sprites().blockIndicator();

        final int bgWidth = sprites.background().width();
        final int bgHeight = sprites.background().height();
        final int bgX = (guiGraphics.guiWidth() - bgWidth) / 2;
        final int bgY = (guiGraphics.guiHeight() - bgHeight) / 2;
        guiGraphics.blitSprite(sprites.background().location(), bgX, bgY, bgWidth, bgHeight);

        final int fullWidth = sprites.full().width();
        final int fullHeight = sprites.full().height();
        final int fullX = (guiGraphics.guiWidth() - fullWidth) / 2;
        final int fullY = (guiGraphics.guiHeight() - fullHeight) / 2;
        final int vHeight = Math.clamp(Mth.ceil(blockingStrength * (fullHeight + 1f)) + 1, 0, fullHeight);
        final int vOffset = fullHeight - vHeight;
        guiGraphics.blitSprite(sprites.full().location(),
                fullWidth, fullHeight, 0, vOffset,
                fullX, fullY + vOffset, fullWidth, vHeight);

        // Reset render state
        guiGraphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.defaultBlendFunc();
    }

    public static record CrosshairSprites(
            ResourceLocation crosshair,
            AttackIndicatorSprites attackIndicator,
            AttackIndicatorSprites mineIndicator,
            BlockIndicatorSprites blockIndicator) {

        /** Sprites derived from {@link Gui} */
        public static final CrosshairSprites DEFAULT = new CrosshairSprites(
                ResourceLocation.withDefaultNamespace("hud/crosshair"),
                new AttackIndicatorSprites(
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_attack_indicator_plus"),
                                16, 16),
                        new GuiSprite(ResourceLocation
                                .withDefaultNamespace(
                                        "hud/crosshair_attack_indicator_background"),
                                16, 4),
                        new GuiSprite(ResourceLocation
                                .withDefaultNamespace(
                                        "hud/crosshair_attack_indicator_progress"),
                                16, 4),
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_attack_indicator_outline"),
                                18, 6)),
                new AttackIndicatorSprites(
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_mine_indicator_plus"),
                                16, 16),
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_mine_indicator_background"),
                                10, 10),
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_mine_indicator_full"),
                                10, 10),
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_mine_indicator_outline"),
                                12, 12)),
                new BlockIndicatorSprites(
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_block_indicator_full"),
                                9, 12),
                        new GuiSprite(ResourceLocation.fromNamespaceAndPath(Slashed.MOD_ID,
                                "hud/crosshair_block_indicator_background"),
                                9, 12)));

        public static record AttackIndicatorSprites(
                GuiSprite plus,
                GuiSprite background,
                GuiSprite full,
                GuiSprite outline) {
        }

        public static record BlockIndicatorSprites(
                GuiSprite full,
                GuiSprite background) {
        }
    }
}
