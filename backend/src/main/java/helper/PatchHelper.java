package helper;

import java.util.function.Consumer;

import org.springframework.util.StringUtils;

public final class PatchHelper {

  private PatchHelper() {
    // utility class
  }

  public static <T> void setIfNotNull(T value, Consumer<T> setter) {
    if (value != null) {
      setter.accept(value);
    }
  }

  public static void setIfHasText(String value, Consumer<String> setter) {
    if (StringUtils.hasText(value)) {
      setter.accept(value.trim());
    }
  }
}

