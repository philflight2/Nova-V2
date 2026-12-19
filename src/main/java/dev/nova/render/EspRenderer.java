package dev.nova.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.*;
import dev.nova.module.*;
import dev.nova.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.rendertype.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;
import org.joml.Matrix4f;

/**
 * ====================  VERSION-SENSITIVE FILE  ====================
 * Rendering internals change almost every Minecraft release. Everything that touches
 * pipelines / render types / the render event lives in THIS file only, so if the build
 * complains, this is the only place to adjust (check genSources + Fabric's rendering docs).
 */
public final class EspRenderer {
    private static RenderType fill(boolean walls) { return walls ? FILL_WALLS : FILL_DEPTH; }
    private static RenderType line(boolean walls) { return walls ? LINE_WALLS : LINE_DEPTH; }

    private static RenderPipeline pipe(String id, RenderPipeline.Snippet base, boolean walls) {
        return RenderPipelines.register(RenderPipeline.builder(base)
                .withLocation(Identifier.fromNamespaceAndPath("nova", "pipeline/" + id))
                .withDepthTestFunction(walls ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
                .withBlend(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT)
                .build());
    }
    private static RenderType type(String n, RenderPipeline p) {
        return RenderType.create("nova_" + n, RenderSetup.builder(p).sortOnUpload().createRenderSetup());
    }

    private static RenderType FILL_WALLS, FILL_DEPTH, LINE_WALLS, LINE_DEPTH;

    public static void init() {
        FILL_WALLS = type("fill_w", pipe("fill_w", RenderPipelines.DEBUG_FILLED_SNIPPET, true));
        FILL_DEPTH = type("fill_d", pipe("fill_d", RenderPipelines.DEBUG_FILLED_SNIPPET, false));
        LINE_WALLS = type("line_w", pipe("line_w", RenderPipelines.LINES_SNIPPET, true));
        LINE_DEPTH = type("line_d", pipe("line_d", RenderPipelines.LINES_SNIPPET, false));

        // Hook: draw after the world. Adjust the event/stage name if your Fabric API differs.
        LevelRenderEvents.END_MAIN.register(ctx -> render(ctx.poseStack(), ctx.bufferSource(), ctx.levelState().cameraRenderState.pos));
    }

    // ------------------------------------------------------------------
    private static void render(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (Module m : ModuleManager.MODULES) {
            if (!(m instanceof EspModule esp) || !m.enabled) continue;
            boolean walls = esp.walls.value;
            boolean drawFill = !esp.mode.is("Outline");
            boolean drawLines = !esp.mode.is("Box");

            for (EspModule.Target t : esp.targets()) {
                VoxelShape shape = mc.level.getBlockState(t.pos()).getShape(mc.level, t.pos());
                AABB box = (shape.isEmpty() ? Shapes.block() : shape).bounds().move(t.pos()).inflate(0.002).move(-cam.x, -cam.y, -cam.z);
                int rgb = t.rgb();

                if (drawFill && esp.fillOpacity.value > 0)
                    filled(pose, buffers.getBuffer(fill(walls)), box, rgb, (int) (esp.fillOpacity.value * 255));
                if (drawLines && esp.lineOpacity.value > 0)
                    lines(pose, buffers.getBuffer(line(walls)), box, rgb, (int) (esp.lineOpacity.value * 255), esp.lineWidth.f());
                if (esp.tracers.value && esp.tracerOpacity.value > 0) {
                    Vec3 c = box.getCenter();
                    // tracer from just in front of the camera (origin, since we are camera-relative)
                    line(pose, buffers.getBuffer(line(true)), 0, 0, 0, c.x, c.y, c.z, rgb, (int) (esp.tracerOpacity.value * 255), 1.5f);
                }
            }
            buffers.endBatch(fill(walls));
            buffers.endBatch(line(walls));
            buffers.endBatch(line(true));
        }
    }

    // ---- geometry helpers ------------------------------------------------
    private static void filled(PoseStack ps, VertexConsumer vc, AABB b, int rgb, int a) {
        Matrix4f m = ps.last().pose();
        float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
        quad(m, vc, rgb, a, x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1); // bottom
        quad(m, vc, rgb, a, x0,y1,z0, x0,y1,z1, x1,y1,z1, x1,y1,z0); // top
        quad(m, vc, rgb, a, x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0); // north
        quad(m, vc, rgb, a, x0,y0,z1, x1,y0,z1, x1,y1,z1, x0,y1,z1); // south
        quad(m, vc, rgb, a, x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0); // west
        quad(m, vc, rgb, a, x1,y0,z0, x1,y1,z0, x1,y1,z1, x1,y0,z1); // east
    }
    private static void quad(Matrix4f m, VertexConsumer vc, int rgb, int a, float... p) {
        for (int i = 0; i < 12; i += 3)
            vc.addVertex(m, p[i], p[i + 1], p[i + 2]).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a);
    }

    private static void lines(PoseStack ps, VertexConsumer vc, AABB b, int rgb, int a, float w) {
        double[] x = {b.minX, b.maxX}, y = {b.minY, b.maxY}, z = {b.minZ, b.maxZ};
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) {
            line(ps, vc, x[0], y[i], z[j], x[1], y[i], z[j], rgb, a, w);
            line(ps, vc, x[i], y[0], z[j], x[i], y[1], z[j], rgb, a, w);
            line(ps, vc, x[i], y[j], z[0], x[i], y[j], z[1], rgb, a, w);
        }
    }
    private static void line(PoseStack ps, VertexConsumer vc, double x0, double y0, double z0, double x1, double y1, double z1, int rgb, int a, float w) {
        PoseStack.Pose p = ps.last();
        float nx = (float) (x1 - x0), ny = (float) (y1 - y0), nz = (float) (z1 - z0);
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len == 0) return;
        nx /= len; ny /= len; nz /= len;
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, bl = rgb & 255;
        vc.addVertex(p, (float) x0, (float) y0, (float) z0).setColor(r, g, bl, a).setNormal(p, nx, ny, nz).setLineWidth(w);
        vc.addVertex(p, (float) x1, (float) y1, (float) z1).setColor(r, g, bl, a).setNormal(p, nx, ny, nz).setLineWidth(w);
    }
}
