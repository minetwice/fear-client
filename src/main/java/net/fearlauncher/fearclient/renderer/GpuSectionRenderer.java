package net.fearlauncher.fearclient.renderer;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.OptionalDouble;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import com.mojang.blaze3d.pipeline.RenderPipeline;

/**
 * Draws sections through the 1.21.11 GPU API.
 *
 * <p>The version matters more than it looks. 1.21.11 removed Tessellator and the old immediate
 * path entirely; geometry now goes through BufferBuilder into MeshData, is uploaded with
 * GpuDevice.createBuffer, and is drawn inside a RenderPass. Anything written against the older
 * API simply does not compile here, which is why the renderer was put behind an interface and
 * this class is one implementation of it.
 *
 * <p>On any version where this class does not exist - anything before 1.21.11 - the launcher ships
 * the no-op instead. That is the crash protection: a missing renderer draws nothing, it does not
 * fail to load.
 *
 * <p>One GpuBuffer per section, keyed by position. Uploading replaces the old buffer rather than
 * growing one, because a section's mesh changes size when the player breaks a block and a buffer
 * sized for the old mesh would either waste memory or need resizing on every edit.
 */
public final class GpuSectionRenderer implements SectionRenderer {

    private static final class SectionBuffers {
        GpuBuffer vertices;
        GpuBuffer indices;
        int indexCount;
        VertexFormat.IndexType indexType;

        void close() {
            if (vertices != null) { vertices.close(); vertices = null; }
            if (indices != null) { indices.close(); indices = null; }
            indexCount = 0;
        }
    }

    private final Map<Long, SectionBuffers> mBuffers = new HashMap<>();
    private RenderPipeline mPipeline;
    private boolean mReady;

    private static long key(int x, int y, int z) {
        return ((long) (x & 0x1FFFFF) << 42) | ((long) (y & 0x1FFFFF) << 21) | (z & 0x1FFFFF);
    }

    @Override
    public void init() {
        try {
            /* The chunk pipeline already exists in vanilla: solid terrain, with the chunk vertex
               format and the atlas sampler. Reusing it means no new GLSL and no new pipeline
               registration - the geometry just arrives from a different place.

               Its field name is not stable. 1.21.11 calls it SOLID_TERRAIN; earlier 1.21.x has it
               under a different name, and pinning one spelling is what made this file fail on
               1.21.10 with "cannot find symbol: variable SOLID_TERRAIN". Looking the candidates up
               by name lets one source serve the whole range instead of one file per version. */
            mPipeline = findTerrainPipeline();
            mReady = mPipeline != null;
        } catch (Throwable t) {
            mReady = false;
        }
    }

    /** The first terrain pipeline this version actually has. */
    private static RenderPipeline findTerrainPipeline() {
        String[] candidates = {
                "SOLID_TERRAIN", "TERRAIN", "SOLID", "SOLID_BLOCK", "CUTOUT_MIPPED"
        };
        for (String name : candidates) {
            try {
                java.lang.reflect.Field f = RenderPipelines.class.getField(name);
                Object v = f.get(null);
                if (v instanceof RenderPipeline) return (RenderPipeline) v;
            } catch (Throwable ignored) {
                // not this version's name
            }
        }
        return null;
    }

    @Override
    public void upload(int sx, int sy, int sz, SectionMesh mesh) {
        if (!mReady) return;
        long k = key(sx, sy, sz);
        SectionBuffers b = mBuffers.get(k);
        if (b == null) {
            b = new SectionBuffers();
            mBuffers.put(k, b);
        }
        b.close();

        if (mesh == null || mesh.indexCount() == 0) return;

        try {
            int vc = mesh.vertexCount();
            ByteBuffer vb = ByteBuffer.allocateDirect(vc * 32);   // pos3 f, uv2 f, light1, pad
            for (int i = 0; i < vc; i++) {
                vb.putFloat(mesh.positions()[i * 3]);
                vb.putFloat(mesh.positions()[i * 3 + 1]);
                vb.putFloat(mesh.positions()[i * 3 + 2]);
                vb.putFloat(mesh.uvs()[i * 2]);
                vb.putFloat(mesh.uvs()[i * 2 + 1]);
                vb.put(mesh.light()[i]);
                vb.put((byte) 0);
                vb.put((byte) 0);
                vb.put((byte) 0);
            }
            vb.flip();

            b.vertices = RenderSystem.getDevice().createBuffer(
                    () -> "fear-section", GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_VERTEX, vb);

            ByteBuffer ib = ByteBuffer.allocateDirect(mesh.indexCount() * 4);
            ib.asIntBuffer().put(mesh.indices(), 0, mesh.indexCount());
            ib.limit(mesh.indexCount() * 4);
            b.indices = RenderSystem.getDevice().createBuffer(
                    () -> "fear-section-idx", GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_INDEX, ib);

            b.indexCount = mesh.indexCount();
            b.indexType = VertexFormat.IndexType.INT;
        } catch (Throwable t) {
            b.close();
        }
    }

    @Override
    public void release(int sx, int sy, int sz) {
        SectionBuffers b = mBuffers.remove(key(sx, sy, sz));
        if (b != null) b.close();
    }

    @Override
    public void draw(int sx, int sy, int sz) {
        if (!mReady) return;
        SectionBuffers b = mBuffers.get(key(sx, sy, sz));
        if (b == null || b.vertices == null || b.indices == null || b.indexCount == 0) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.getMainRenderTarget() == null) return;

        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "fear-section-draw",
                mc.getMainRenderTarget().getColorTextureView(),
                OptionalInt.empty(),
                mc.getMainRenderTarget().getDepthTextureView(),
                OptionalDouble.empty())) {
            pass.setPipeline(mPipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setVertexBuffer(0, b.vertices);
            pass.setIndexBuffer(b.indices, b.indexType);
            pass.drawIndexed(0, 0, b.indexCount, 1);
        } catch (Throwable ignored) {
            // a section that will not draw is a section that is not drawn; it is not a reason
            // to take the frame down
        }
    }

    @Override
    public void close() {
        for (SectionBuffers b : mBuffers.values()) b.close();
        mBuffers.clear();
        mReady = false;
    }
}
