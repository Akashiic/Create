package com.akashic.modern.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** Caco de um bloco. */
public class TerrainParticle extends PieceParticle {

    private final BlockPos pos;

    public TerrainParticle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
        BlockState state) {
        this(level, x, y, z, xSpeed, ySpeed, zSpeed, state, BlockPos.containing(x, y, z));
    }

    public TerrainParticle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
        BlockState state, BlockPos pos) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.pos = pos;
        updateSprite(state, null);
        int tint = state.is(Blocks.GRASS_BLOCK) ? -1 : BlockColors.INSTANCE.getColor(state, level, pos, 0);
        setColor(0.6F * (tint >> 16 & 255) / 255, 0.6F * (tint >> 8 & 255) / 255, 0.6F * (tint & 255) / 255);
    }

    /** Troca o desenho pelo do bloco naquele lugar, que pode depender do que há em volta ou dentro dele. */
    public Particle updateSprite(BlockState state, BlockPos pos) {
        if (state.getBlock() instanceof ModernBlock) {
            setSprite(BlockRenderDispatcher.INSTANCE.getTexture(state, level, pos == null ? this.pos : pos));
            return this;
        }
        IIcon icon = state.getBlock()
            .getIcon(0, state.getMeta());
        setSprite(
            icon != null ? sprite(icon)
                : ((TextureMap) Minecraft.getMinecraft()
                    .getTextureManager()
                    .getTexture(TextureMap.locationBlocksTexture)).getAtlasSprite("missingno"));
        return this;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    /** Dentro de um bloco cheio não há luz; usa a do bloco de onde o caco saiu. */
    @Override
    public int getLightColor(float partialTicks) {
        int light = super.getLightColor(partialTicks);
        return light == 0 && level.hasChunkAt(pos) ? LevelRenderer.getLightColor(level, pos) : light;
    }
}
