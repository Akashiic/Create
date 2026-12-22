package com.akashic.modern.world.phys.shapes;

@FunctionalInterface
public interface BooleanOp {

    BooleanOp AND = (a, b) -> a && b;
    BooleanOp OR = (a, b) -> a || b;
    BooleanOp ONLY_FIRST = (a, b) -> a && !b;
    BooleanOp ONLY_SECOND = (a, b) -> !a && b;
    BooleanOp NOT_SAME = (a, b) -> a != b;

    boolean apply(boolean first, boolean second);
}
