package dev.engine_room.flywheel.api.visualization;

/** Mundo em que o Flywheel poderia desenhar. Existe só porque o código do Create a implementa. */
public interface VisualizationLevel {

    default boolean supportsVisualization() {
        return false;
    }
}
