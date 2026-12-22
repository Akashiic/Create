package net.createmod.catnip.math;

import static com.akashic.modern.core.Direction.DOWN;
import static com.akashic.modern.core.Direction.EAST;
import static com.akashic.modern.core.Direction.NORTH;
import static com.akashic.modern.core.Direction.SOUTH;
import static com.akashic.modern.core.Direction.UP;
import static com.akashic.modern.core.Direction.WEST;

import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;

/**
 * A bunch of methods that got stripped out of Direction in 1.15
 *
 * @author Mojang
 */
public class DirectionHelper {

	public static Direction rotateAround(Direction dir, Axis axis) {
		switch (axis) {
			case X:
				if (dir != WEST && dir != EAST) {
					return rotateX(dir);
				}

				return dir;
			case Y:
				if (dir != UP && dir != DOWN) {
					return dir.getClockWise();
				}

				return dir;
			case Z:
				if (dir != NORTH && dir != SOUTH) {
					return rotateZ(dir);
				}

				return dir;
			default:
				throw new IllegalStateException("Unable to get CW facing for axis " + axis);
		}
	}

	public static Direction rotateX(Direction dir) {
		return switch (dir) {
			case NORTH -> DOWN;
			case EAST, WEST -> throw new IllegalStateException("Unable to get X-rotated facing of " + dir);
			case SOUTH -> UP;
			case UP -> NORTH;
			case DOWN -> SOUTH;
		};
	}

	public static Direction rotateZ(Direction dir) {
		return switch (dir) {
			case EAST -> DOWN;
			case SOUTH, NORTH -> throw new IllegalStateException("Unable to get Z-rotated facing of " + dir);
			case WEST -> UP;
			case UP -> EAST;
			case DOWN -> WEST;
		};
	}

	public static Direction getPositivePerpendicular(Axis horizontalAxis) {
		return horizontalAxis == Axis.X ? SOUTH : EAST;
	}

}
