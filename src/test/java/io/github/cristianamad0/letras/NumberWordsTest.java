package io.github.cristianamad0.letras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class NumberWordsTest {

  private static void check(long n, String expected) {
    assertEquals(expected, NumberWords.of(n));
  }

  @Test
  void unitsTeensAndTwenties() {
    check(0, "cero");
    check(1, "uno");
    check(9, "nueve");
    check(10, "diez");
    check(15, "quince");
    check(16, "dieciséis");
    check(19, "diecinueve");
    check(20, "veinte");
    check(21, "veintiuno");
    check(22, "veintidós");
    check(23, "veintitrés");
    check(26, "veintiséis");
    check(29, "veintinueve");
  }

  @Test
  void tensAndHundreds() {
    check(30, "treinta");
    check(31, "treinta y uno");
    check(45, "cuarenta y cinco");
    check(99, "noventa y nueve");
    check(100, "cien");
    check(101, "ciento uno");
    check(110, "ciento diez");
    check(121, "ciento veintiuno");
    check(200, "doscientos");
    check(500, "quinientos");
    check(555, "quinientos cincuenta y cinco");
    check(700, "setecientos");
    check(999, "novecientos noventa y nueve");
  }

  @Test
  void thousands() {
    check(1000, "mil");
    check(1001, "mil uno");
    check(1234, "mil doscientos treinta y cuatro");
    check(2000, "dos mil");
    check(21_000, "veintiún mil");
    check(31_000, "treinta y un mil");
    check(100_000, "cien mil");
    check(101_000, "ciento un mil");
    check(121_121, "ciento veintiún mil ciento veintiuno");
    check(999_999, "novecientos noventa y nueve mil novecientos noventa y nueve");
  }

  @Test
  void millionsAndBillions() {
    check(1_000_000, "un millón");
    check(1_000_001, "un millón uno");
    check(2_000_000, "dos millones");
    check(2_500_000, "dos millones quinientos mil");
    check(21_000_000, "veintiún millones");
    check(101_000_000, "ciento un millones");
    check(1_000_000_000L, "mil millones");
    check(1_500_000_000L, "mil quinientos millones");
    check(21_000_000_000L, "veintiún mil millones");
    check(1_000_000_000_000L, "un billón");
    check(2_000_000_000_000L, "dos billones");
    check(1_500_000_000_000L, "un billón quinientos mil millones");
    check(
        NumberWords.MAX,
        "novecientos noventa y nueve mil novecientos noventa y nueve billones "
            + "novecientos noventa y nueve mil novecientos noventa y nueve millones "
            + "novecientos noventa y nueve mil novecientos noventa y nueve");
  }

  @Test
  void beforeANounUnBecomesShort() {
    assertEquals("un", NumberWords.beforeNoun(1));
    assertEquals("veintiún", NumberWords.beforeNoun(21));
    assertEquals("treinta y un", NumberWords.beforeNoun(31));
    assertEquals("ciento un", NumberWords.beforeNoun(101));
    assertEquals("un millón un", NumberWords.beforeNoun(1_000_001));
    assertEquals("veintidós", NumberWords.beforeNoun(22));
  }

  @Test
  void negativesAndRange() {
    check(-15, "menos quince");
    assertThrows(IllegalArgumentException.class, () -> NumberWords.of(NumberWords.MAX + 1));
    assertThrows(IllegalArgumentException.class, () -> NumberWords.of(Long.MIN_VALUE));
    assertEquals("mil", NumberWords.of(BigInteger.valueOf(1000)));
    assertThrows(
        IllegalArgumentException.class, () -> NumberWords.of(BigInteger.TEN.pow(18)));
  }
}
