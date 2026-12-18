package parkinggame.model;

/**
 * The kinds of parking slots. Each type has a name, the biggest car it can take
 * and a width offset relative to the standard slot width of the current difficulty.
 */
public enum SlotType {
    COMPACT("Compact", SizeCategory.SMALL, -12),
    STANDARD("Standard", SizeCategory.MEDIUM, 0),
    LARGE("Large", SizeCategory.LARGE, 12);

    private final String label;
    private final SizeCategory maxSize;
    private final double widthOffset;

    SlotType(String label, SizeCategory maxSize, double widthOffset) {
        this.label = label;
        this.maxSize = maxSize;
        this.widthOffset = widthOffset;
    }

    public String getLabel() {
        return label;
    }

    public double getWidthOffset() {
        return widthOffset;
    }

    /** True if a car of the given size category fits into this kind of slot. */
    public boolean canFit(SizeCategory size) {
        return size.ordinal() <= maxSize.ordinal();
    }
}
