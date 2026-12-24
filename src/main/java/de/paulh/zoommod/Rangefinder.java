package de.paulh.zoommod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Shows the name and distance of the block or entity under the crosshair while zoomed. */
@Mod.EventBusSubscriber(modid = ZoomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class Rangefinder {
    /** Current text, null = nothing to show. */
    private static Component text;

    private Rangefinder() {}

    /** Once per tick, because the ray is too long to cast every frame. */
    static void tick() {
        text = ZoomConfig.RANGEFINDER.get() && ZoomHandler.isZoomActive() ? measure() : null;
    }

    private static Component measure() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Entity viewer = mc.getCameraEntity();
        if (viewer == null) return null;

        Vec3 eye = viewer.getEyePosition();
        Vec3 end = eye.add(viewer.getViewVector(1.0f).scale(mc.options.getEffectiveRenderDistance() * 16.0));

        // VISUAL looks through grass and glass. Water counts as a target, unless the camera is in it.
        ClipContext.Fluid fluid = mc.gameRenderer.getMainCamera().getFluidInCamera() == FogType.NONE
                ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
        BlockHitResult block = viewer.level().clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, fluid, viewer) {
            @Override
            public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
                // Look through blocks that aren't drawn, such as barriers.
                return state.getRenderShape() == RenderShape.INVISIBLE ? Shapes.empty() : super.getBlockShape(state, level, pos);
            }
        });
        end = block.getLocation();

        // Only entities the player can see: not invisible, and close enough to be drawn.
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(viewer, eye, end, new AABB(eye, end).inflate(1.0),
                e -> e.isPickable() && !e.isSpectator() && !e.isInvisibleTo(player)
                        && e.shouldRender(eye.x, eye.y, eye.z) && !e.isPassengerOfSameVehicle(viewer),
                eye.distanceToSqr(end));

        // The kind of entity, not its name, so players who hide their name tag stay anonymous.
        if (entity != null) return format(entity.getEntity().getType().getDescription(), eye, entity);
        if (block.getType() == HitResult.Type.MISS) return null;
        return format(viewer.level().getBlockState(block.getBlockPos()).getBlock().getName(), eye, block);
    }

    private static Component format(Component name, Vec3 eye, HitResult hit) {
        return Component.translatable("zoommod.rangefinder", name, Math.round(eye.distanceTo(hit.getLocation())));
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), "rangefinder", (gui, graphics, partialTick, width, height) -> {
            if (text == null || gui.getMinecraft().options.hideGui) return;
            gui.setupOverlayRenderState(true, false);
            // Below the attack indicator, which ends 25 pixels under the crosshair.
            graphics.drawCenteredString(gui.getFont(), text, width / 2, height / 2 + 28, 0xFFFFFF);
        });
    }
}
