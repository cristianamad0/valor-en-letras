package io.github.cristianamad0.letras;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/**
 * Amounts of Colombian pesos written in words, for invoices, checks, contracts and deeds.
 *
 * <p>Instances are immutable; each option returns a new instance.
 *
 * <pre>{@code
 * MoneyWords.pesos().format(2_500_000);
 * // "dos millones quinientos mil pesos"
 *
 * MoneyWords.pesos().format(new BigDecimal("1250.50"));
 * // "mil doscientos cincuenta pesos con cincuenta centavos"
 *
 * MoneyWords.notarial().format(250_000_000);
 * // "DOSCIENTOS CINCUENTA MILLONES DE PESOS M/CTE ($250.000.000,oo)"
 * }</pre>
 */
public final class MoneyWords {

  /** How the first letters are written. */
  public enum Case {
    /** {@code dos millones de pesos}. */
    LOWER,
    /** {@code Dos millones de pesos}, as on most checks. */
    CAPITALIZED,
    /** {@code DOS MILLONES DE PESOS}, as in deeds and promissory notes. */
    UPPER
  }

  private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

  private final Case letterCase;
  private final String suffix;
  private final boolean centsAsFraction;
  private final boolean amountInFigures;

  private MoneyWords(Case letterCase, String suffix, boolean centsAsFraction, boolean figures) {
    this.letterCase = letterCase;
    this.suffix = suffix;
    this.centsAsFraction = centsAsFraction;
    this.amountInFigures = figures;
  }

  /**
   * The plain style: lowercase, cents in words, nothing added.
   *
   * @return {@code "dos millones de pesos"} style
   */
  public static MoneyWords pesos() {
    return new MoneyWords(Case.LOWER, null, false, false);
  }

  /**
   * The style notaries and legal documents use: uppercase, {@code M/CTE} ("moneda corriente") and
   * the amount in figures with {@code ,oo} when there are no cents.
   *
   * @return {@code "DOS MILLONES DE PESOS M/CTE ($2.000.000,oo)"} style
   */
  public static MoneyWords notarial() {
    return new MoneyWords(Case.UPPER, "M/CTE", false, true);
  }

  /**
   * Returns a copy with another letter case.
   *
   * @param letterCase the case to use
   * @return the new instance
   */
  public MoneyWords withCase(Case letterCase) {
    return new MoneyWords(
        Objects.requireNonNull(letterCase, "letterCase"), suffix, centsAsFraction, amountInFigures);
  }

  /**
   * Returns a copy that writes a text after the amount, for example {@code M/CTE} or {@code
   * moneda corriente}.
   *
   * @param suffix the text to add; null or blank removes it
   * @return the new instance
   */
  public MoneyWords withSuffix(String suffix) {
    String clean = suffix == null || suffix.isBlank() ? null : suffix.trim();
    return new MoneyWords(letterCase, clean, centsAsFraction, amountInFigures);
  }

  /**
   * Returns a copy that writes cents as a fraction, {@code con 50/100}, instead of in words.
   *
   * @return the new instance
   */
  public MoneyWords withCentsAsFraction() {
    return new MoneyWords(letterCase, suffix, true, amountInFigures);
  }

  /**
   * Returns a copy that adds the amount in figures in parentheses, Colombian style: {@code
   * ($2.500.000,oo)} or {@code ($1.250,50)}.
   *
   * @return the new instance
   */
  public MoneyWords withAmountInFigures() {
    return new MoneyWords(letterCase, suffix, centsAsFraction, true);
  }

  /**
   * Writes a whole number of pesos.
   *
   * @param pesos the amount, up to {@link NumberWords#MAX}
   * @return the amount in words
   */
  public String format(long pesos) {
    return format(BigDecimal.valueOf(pesos));
  }

  /**
   * Writes an amount of pesos with up to two decimals.
   *
   * @param amount the amount, for example {@code new BigDecimal("1250.50")}
   * @return the amount in words
   * @throws IllegalArgumentException if the amount has more than two decimals or is too large
   */
  public String format(BigDecimal amount) {
    Objects.requireNonNull(amount, "amount");
    BigDecimal exact;
    try {
      exact = amount.setScale(2, RoundingMode.UNNECESSARY);
    } catch (ArithmeticException e) {
      throw new IllegalArgumentException("Amounts can have at most two decimals: " + amount, e);
    }
    boolean negative = exact.signum() < 0;
    BigDecimal abs = exact.abs();
    long pesos = abs.setScale(0, RoundingMode.DOWN).longValueExact();
    int cents = abs.subtract(BigDecimal.valueOf(pesos)).multiply(HUNDRED).intValueExact();
    if (pesos > NumberWords.MAX) {
      throw new IllegalArgumentException("Amount out of range: " + amount);
    }

    StringBuilder text = new StringBuilder();
    if (negative) {
      text.append("menos ");
    }
    text.append(pesosPart(pesos));
    if (cents > 0) {
      text.append(" con ");
      if (centsAsFraction) {
        text.append(String.format(Locale.ROOT, "%02d/100", cents));
      } else {
        text.append(NumberWords.beforeNoun(cents)).append(cents == 1 ? " centavo" : " centavos");
      }
    }
    String words = applyCase(text.toString());
    if (suffix != null) {
      words = words + " " + suffix;
    }
    if (amountInFigures) {
      words = words + " (" + figures(negative, pesos, cents) + ")";
    }
    return words;
  }

  private static String pesosPart(long pesos) {
    if (pesos == 0) {
      return "cero pesos";
    }
    if (pesos == 1) {
      return "un peso";
    }
    String number = NumberWords.beforeNoun(pesos);
    // RAE: "un millón de pesos", "dos millones de pesos", but "un millón quinientos mil pesos".
    boolean endsInMillions =
        number.endsWith("millón")
            || number.endsWith("millones")
            || number.endsWith("billón")
            || number.endsWith("billones");
    return number + (endsInMillions ? " de pesos" : " pesos");
  }

  private String applyCase(String text) {
    switch (letterCase) {
      case UPPER:
        return text.toUpperCase(Locale.forLanguageTag("es-CO"));
      case CAPITALIZED:
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
      case LOWER:
      default:
        return text;
    }
  }

  /** Colombian figures: dots for thousands, comma for cents, ",oo" for no cents. */
  static String figures(boolean negative, long pesos, int cents) {
    String digits = Long.toString(pesos);
    StringBuilder grouped = new StringBuilder();
    int first = digits.length() % 3 == 0 ? 3 : digits.length() % 3;
    grouped.append(digits, 0, first);
    for (int i = first; i < digits.length(); i += 3) {
      grouped.append('.').append(digits, i, i + 3);
    }
    String centsText = cents == 0 ? "oo" : String.format(Locale.ROOT, "%02d", cents);
    return (negative ? "-$" : "$") + grouped + "," + centsText;
  }
}
