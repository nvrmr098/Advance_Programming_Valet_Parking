package parkinggame.model;

/**
 * Size class of a car. A parking slot can only take cars up to a certain size category.
 * The order of the constants matters: SMALL is smaller than MEDIUM, and so on.
 */
public enum SizeCategory {
    SMALL,
    MEDIUM,
    LARGE
}
