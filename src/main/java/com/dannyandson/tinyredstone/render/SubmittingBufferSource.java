package com.dannyandson.tinyredstone.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapts the panel renderers' getBuffer-style geometry to 26.2's submit nodes.
 * Positions are transformed while captured, so submissions use an identity pose.
 */
public final class SubmittingBufferSource {
    public static final RenderType SOLID = RenderTypes.itemCutout(TextureAtlas.LOCATION_BLOCKS);
    public static final RenderType TRANSLUCENT = RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS, false);

    private final SubmitNodeCollector collector;
    private final Map<RenderType, List<CapturedVertex>> batches = new LinkedHashMap<>();
    private final Map<RenderType, CapturingVertexConsumer> consumers = new LinkedHashMap<>();

    public SubmittingBufferSource() {
        this(null);
    }

    public SubmittingBufferSource(SubmitNodeCollector collector) {
        this.collector = collector;
    }

    public VertexConsumer getBuffer(RenderType renderType) {
        return consumers.computeIfAbsent(renderType, type -> new CapturingVertexConsumer(getVertices(type)));
    }

    public List<CapturedVertex> getVertices(RenderType renderType) {
        return batches.computeIfAbsent(renderType, type -> new ArrayList<>());
    }

    public void flush() {
        for (CapturingVertexConsumer consumer : consumers.values()) {
            consumer.flushVertex();
        }

        if (collector == null) {
            return;
        }

        PoseStack poseStack = new PoseStack();
        for (Map.Entry<RenderType, List<CapturedVertex>> batch : batches.entrySet()) {
            List<CapturedVertex> vertices = batch.getValue();
            if (!vertices.isEmpty()) {
                collector.submitCustomGeometry(poseStack, batch.getKey(), (pose, consumer) -> {
                    for (CapturedVertex vertex : vertices) {
                        vertex.emit(pose, consumer);
                    }
                });
            }
        }
    }

    public static final class CapturedVertex {
        private final float x, y, z;
        private final int color;
        private final boolean hasUv;
        private final float u, v;
        private final boolean hasOverlay;
        private final int overlay;
        private final boolean hasLight;
        private final int light;
        private final boolean hasNormal;
        private final float normalX, normalY, normalZ;
        private final boolean hasUv3;
        private final float u3, v3;
        private final boolean hasLineWidth;
        private final float lineWidth;

        private CapturedVertex(float x, float y, float z, int color, boolean hasUv, float u, float v,
                               boolean hasOverlay, int overlay, boolean hasLight, int light,
                               boolean hasNormal, float normalX, float normalY, float normalZ,
                               boolean hasUv3, float u3, float v3,
                               boolean hasLineWidth, float lineWidth) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color;
            this.hasUv = hasUv;
            this.u = u;
            this.v = v;
            this.hasOverlay = hasOverlay;
            this.overlay = overlay;
            this.hasLight = hasLight;
            this.light = light;
            this.hasNormal = hasNormal;
            this.normalX = normalX;
            this.normalY = normalY;
            this.normalZ = normalZ;
            this.hasUv3 = hasUv3;
            this.u3 = u3;
            this.v3 = v3;
            this.hasLineWidth = hasLineWidth;
            this.lineWidth = lineWidth;
        }

        public void emit(PoseStack.Pose pose, VertexConsumer consumer) {
            // 26.2's BufferBuilder requires every element in the render type's vertex format.
            // Emit all of them, using safe defaults for attributes the original caller omitted.
            // Overlay must default to NO_OVERLAY, not 0: (0,0) samples the red damage flash.
            int overlayCoords = hasOverlay ? overlay : net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
            int lightCoords = hasLight ? light : 0xF000F0;
            consumer.addVertex(pose, x, y, z)
                    .setColor(color)
                    .setUv(u, v)
                    .setUv1(overlayCoords & 0xFFFF, overlayCoords >>> 16)
                    .setUv2(lightCoords & 0xFFFF, lightCoords >>> 16)
                    .setUv3(hasUv3 ? u3 : 0f, hasUv3 ? v3 : 0f)
                    .setNormal(pose, hasNormal ? normalX : 0f, hasNormal ? normalY : 0f, hasNormal ? normalZ : 1f);
            if (hasLineWidth) consumer.setLineWidth(lineWidth);
        }
    }

    private static final class CapturingVertexConsumer implements VertexConsumer {
        private final List<CapturedVertex> vertices;
        private float x, y, z;
        private int color = 0xFFFFFFFF;
        private boolean hasUv;
        private float u, v;
        private boolean hasOverlay;
        private int overlay;
        private boolean hasLight;
        private int light;
        private boolean hasNormal;
        private float normalX, normalY, normalZ;
        private boolean hasUv3;
        private float u3, v3;
        private boolean hasLineWidth;
        private float lineWidth;
        private boolean hasPosition;

        private CapturingVertexConsumer(List<CapturedVertex> vertices) {
            this.vertices = vertices;
        }

        private void flushVertex() {
            if (hasPosition) {
                vertices.add(new CapturedVertex(x, y, z, color, hasUv, u, v, hasOverlay, overlay,
                        hasLight, light, hasNormal, normalX, normalY, normalZ, hasUv3, u3, v3,
                        hasLineWidth, lineWidth));
                hasPosition = false;
            }
        }

        private VertexConsumer begin(float x, float y, float z) {
            flushVertex();
            this.x = x;
            this.y = y;
            this.z = z;
            color = 0xFFFFFFFF;
            hasUv = false;
            u = v = 0;
            hasOverlay = false;
            overlay = 0;
            hasLight = false;
            light = 0;
            hasNormal = false;
            normalX = normalY = normalZ = 0;
            hasUv3 = false;
            u3 = v3 = 0;
            hasLineWidth = false;
            lineWidth = 0;
            hasPosition = true;
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return begin(x, y, z);
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            color = (a << 24) | (r << 16) | (g << 8) | b;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            this.color = color;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.u = u;
            this.v = v;
            hasUv = true;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            overlay = (v << 16) | (u & 0xFFFF);
            hasOverlay = true;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            light = (v << 16) | (u & 0xFFFF);
            hasLight = true;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            this.u3 = u;
            this.v3 = v;
            hasUv3 = true;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            normalX = x;
            normalY = y;
            normalZ = z;
            hasNormal = true;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float lineWidth) {
            this.lineWidth = lineWidth;
            hasLineWidth = true;
            return this;
        }
    }
}
