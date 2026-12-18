package lhm.util;

/** One place for checking the OCL rules. */
public final class Rules {
    private Rules() { }

    public static void require(boolean condition, String message) {
        if (!condition) throw new BusinessRuleException(message);
    }

    public static void ensure(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Postcondition failed: " + message);
    }
}
