package io.github.cristianamad0.letras;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Whole numbers written in Spanish words, following the RAE rules used in Colombia.
 *
 * <p>Large numbers use the long scale: {@code mil millones} is 10<sup>9</sup> and {@code billón} is
 * 10<sup>12</sup>. The supported range is up to 999 999 billones (10<sup>18</sup> - 1).
 *
 * <pre>{@code
 * NumberWords.of(1234);           // "mil doscientos treinta y cuatro"
 * NumberWords.of(21);             // "veintiuno"
 * NumberWords.beforeNoun(21);     // "veintiún" (as in "veintiún pesos")
 * NumberWords.of(1_500_000_000L); // "mil quinientos millones"
 * }</pre>
 */
public final class NumberWords {

  /** Largest supported absolute value: 10^18 - 1. */
  public static final long MAX = 999_999_999_999_999_999L;

  private static final String[] UNITS = {
    "cero", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve",
    "diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho",
    "diecinueve", "veinte", "veintiuno", "veintidós", "veintitrés", "veinticuatro", "veinticinco",
    "veintiséis", "veintisiete", "veintiocho", "veintinueve"
  };

  private static final String[] TENS = {
    "", "", "", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"
  };

  private static final String[] HUNDREDS = {
    "", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos",
    "setecientos", "ochocientos", "novecientos"
  };

  private static final long MILLION = 1_000_000L;
  private static final long BILLION = 1_000_000_000_000L;

  private NumberWords() {}

  /**
   * Writes a number on its own, for example when counting: {@code 21} is {@code veintiuno}.
   *
   * @param number the number, between {@code -MAX} and {@code MAX}
   * @return the words in lowercase; negative numbers start with {@code menos}
   */
  public static String of(long number) {
    return write(number, false);
  }

  /**
   * Writes a number that goes before a masculine noun, shortening {@code uno} to {@code un}: {@code
   * 21} is {@code veintiún}, {@code 101} is {@code ciento un}.
   *
   * @param number the number, between {@code -MAX} and {@code MAX}
   * @return the words in lowercase
   */
  public static String beforeNoun(long number) {
    return write(number, true);
  }

  /**
   * Same as {@link #of(long)} for a {@link BigInteger}.
   *
   * @param number the number, between {@code -MAX} and {@code MAX}
   * @return the words in lowercase
   */
  public static String of(BigInteger number) {
    return of(toLong(number));
  }

  private static long toLong(BigInteger number) {
    if (number.abs().compareTo(BigInteger.valueOf(MAX)) > 0) {
      throw new IllegalArgumentException("Number out of range: " + number);
    }
    return number.longValueExact();
  }

  private static String write(long number, boolean beforeNoun) {
    if (number < -MAX || number > MAX) {
      throw new IllegalArgumentException("Number out of range: " + number);
    }
    if (number == 0) {
      return "cero";
    }
    if (number < 0) {
      return "menos " + write(-number, beforeNoun);
    }
    long billions = number / BILLION;
    long millions = (number % BILLION) / MILLION;
    long rest = number % MILLION;

    List<String> parts = new ArrayList<>();
    if (billions > 0) {
      parts.add(billions == 1 ? "un billón" : belowMillion(billions, true) + " billones");
    }
    if (millions > 0) {
      parts.add(millions == 1 ? "un millón" : belowMillion(millions, true) + " millones");
    }
    if (rest > 0) {
      parts.add(belowMillion(rest, beforeNoun));
    }
    return String.join(" ", parts);
  }

  /** 1 to 999 999. */
  private static String belowMillion(long number, boolean beforeNoun) {
    int thousands = (int) (number / 1000);
    int rest = (int) (number % 1000);
    List<String> parts = new ArrayList<>();
    if (thousands > 0) {
      // "mil", never "un mil"; the multiplier always drops the final "o": "veintiún mil".
      parts.add(thousands == 1 ? "mil" : belowThousand(thousands, true) + " mil");
    }
    if (rest > 0) {
      parts.add(belowThousand(rest, beforeNoun));
    }
    return String.join(" ", parts);
  }

  /** 1 to 999. */
  private static String belowThousand(int number, boolean beforeNoun) {
    if (number == 100) {
      return "cien";
    }
    int hundreds = number / 100;
    int rest = number % 100;
    if (hundreds == 0) {
      return belowHundred(rest, beforeNoun);
    }
    if (rest == 0) {
      return HUNDREDS[hundreds];
    }
    return HUNDREDS[hundreds] + " " + belowHundred(rest, beforeNoun);
  }

  /** 1 to 99. */
  private static String belowHundred(int number, boolean beforeNoun) {
    if (number < 30) {
      if (beforeNoun && number == 1) {
        return "un";
      }
      if (beforeNoun && number == 21) {
        return "veintiún";
      }
      return UNITS[number];
    }
    int tens = number / 10;
    int unit = number % 10;
    if (unit == 0) {
      return TENS[tens];
    }
    String unitWord = beforeNoun && unit == 1 ? "un" : UNITS[unit];
    return TENS[tens] + " y " + unitWord;
  }
}
