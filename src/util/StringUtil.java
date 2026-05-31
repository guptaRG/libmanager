package util;

import java.util.Objects;

public class StringUtil {

    public static boolean isStringValid(String x) {
        return Objects.nonNull(x) && !x.isBlank();
    }
}
