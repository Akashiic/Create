package com.simibubi.create.content.trains.track;

import net.minecraft.block.Block;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

public class TrackVoxelShapes {

	public static VoxelShape orthogonal() {
		return Shapes.box16(-14, 0, 0, 16 + 14, 4, 16);
	}

	public static VoxelShape longOrthogonalX() {
		return Shapes.box16(-3.3, 0, -14, 19.3, 4, 16 + 14);
	}

	public static VoxelShape longOrthogonalZ() {
		return Shapes.box16(-14, 0, -3.3, 16 + 14, 4, 19.3);
	}

	public static VoxelShape longOrthogonalZOffset() {
		return Shapes.box16(-14, 0, 0, 16 + 14, 4, 24);
	}

	public static VoxelShape ascending() {
		VoxelShape shape = Shapes.box16(-14, 0, 0, 16 + 14, 4, 4);
		VoxelShape[] shapes = new VoxelShape[6];
		for (int i = 0; i < 6; i++) {
			int off = (i + 1) * 2;
			shapes[i] = Shapes.box16(-14, off, off, 16 + 14, 4 + off, 4 + off);
		}
		return Shapes.or(shape, shapes);
	}

	public static VoxelShape diagonal() {
		VoxelShape shape = Shapes.box16(0, 0, 0, 16, 4, 16);
		VoxelShape[] shapes = new VoxelShape[12];
		int off = 0;

		for (int i = 0; i < 6; i++) {
			off = (i + 1) * 2;
			shapes[i * 2] = Shapes.box16(off, 0, off, 16 + off, 4, 16 + off);
			shapes[i * 2 + 1] = Shapes.box16(-off, 0, -off, 16 - off, 4, 16 - off);
		}

		shape = Shapes.or(shape, shapes);

		off = 10 * 2;
		shape = Shapes.join(shape, Shapes.box16(off, 0, off, 16 + off, 4, 16 + off), BooleanOp.ONLY_FIRST);
		shape = Shapes.join(shape, Shapes.box16(-off, 0, -off, 16 - off, 4, 16 - off), BooleanOp.ONLY_FIRST);

		off = 4 * 2;
		shape = Shapes.or(shape, Shapes.box16(off, 0, off, 16 + off, 4, 16 + off));
		shape = Shapes.or(shape, Shapes.box16(-off, 0, -off, 16 - off, 4, 16 - off));

		return shape.optimize();
	}

}
