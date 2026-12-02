package top.qiguaiaaaa.youranaddition.enums;

public enum YouranFlashType {
    INCREASE(3, 3),
    DECREASE(3, 3);

    public final int backgroundShift;
    public final int foregroundShift;

    private YouranFlashType(int backgroundShift, int foregroundShift) {
        this.backgroundShift = backgroundShift;
        this.foregroundShift = foregroundShift;
    }
}
