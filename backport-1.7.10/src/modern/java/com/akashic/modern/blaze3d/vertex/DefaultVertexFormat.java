package com.akashic.modern.blaze3d.vertex;

public final class DefaultVertexFormat {

    public static final VertexFormat BLOCK = new VertexFormat(true, true, false, true, true);
    public static final VertexFormat NEW_ENTITY = new VertexFormat(true, true, true, true, true);
    public static final VertexFormat PARTICLE = new VertexFormat(true, true, false, true, false);
    public static final VertexFormat POSITION = new VertexFormat(false, false, false, false, false);
    public static final VertexFormat POSITION_COLOR = new VertexFormat(true, false, false, false, false);
    public static final VertexFormat POSITION_COLOR_NORMAL = new VertexFormat(true, false, false, false, true);
    public static final VertexFormat POSITION_COLOR_LIGHTMAP = new VertexFormat(true, false, false, true, false);
    public static final VertexFormat POSITION_TEX = new VertexFormat(false, true, false, false, false);
    public static final VertexFormat POSITION_TEX_COLOR = new VertexFormat(true, true, false, false, false);
    public static final VertexFormat POSITION_COLOR_TEX_LIGHTMAP = new VertexFormat(true, true, false, true, false);

    private DefaultVertexFormat() {}
}
