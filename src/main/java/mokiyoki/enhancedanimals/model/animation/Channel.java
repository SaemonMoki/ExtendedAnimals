package mokiyoki.enhancedanimals.model.animation;

public enum Channel {
    X,
    Y,
    Z,
    X_ROT,
    Y_ROT,
    Z_ROT;

    public static final int COUNT = values().length;

    public boolean isRotation() {
        return this.ordinal() >= 3;
    }
}
