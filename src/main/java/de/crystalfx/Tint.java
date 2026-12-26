package de.crystalfx;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Färbt alle Eckpunkte eines Modells ein. */
public record Tint(VertexConsumer out, int r, int g, int b) implements VertexConsumer {
    @Override
    public VertexConsumer addVertex(float x, float y, float z) { out.addVertex(x, y, z); return this; }
    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        out.setColor(red * r / 255, green * g / 255, blue * b / 255, alpha);
        return this;
    }
    @Override
    public VertexConsumer setUv(float u, float v) { out.setUv(u, v); return this; }
    @Override
    public VertexConsumer setUv1(int u, int v) { out.setUv1(u, v); return this; }
    @Override
    public VertexConsumer setUv2(int u, int v) { out.setUv2(u, v); return this; }
    @Override
    public VertexConsumer setNormal(float x, float y, float z) { out.setNormal(x, y, z); return this; }
}
