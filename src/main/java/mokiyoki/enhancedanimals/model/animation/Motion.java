package mokiyoki.enhancedanimals.model.animation;

public enum Motion {
    MOVE_X,
    MOVE_Y,
    MOVE_Z,
    ROTATE_X,
    ROTATE_Y,
    ROTATE_Z;

    public static final int COUNT = values().length;

    public boolean isRotation() {
        return this.ordinal() >= 3;
    }
}
