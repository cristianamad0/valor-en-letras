package io.github.cristianamad0.letras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyWordsTest {

  private final MoneyWords plain = MoneyWords.pesos();

  @Test
  void wholePesos() {
    assertEquals("cero pesos", plain.format(0));
    assertEquals("un peso", plain.format(1));
    assertEquals("veintiún pesos", plain.format(21));
    assertEquals("cien pesos", plain.format(100));
    assertEquals("ciento un pesos", plain.format(101));
    assertEquals("mil pesos", plain.format(1000));
    assertEquals("veintiún mil pesos", plain.format(21_000));
    assertEquals("dos millones quinientos mil pesos", plain.format(2_500_000));
  }

  @Test
  void deGoesAfterRoundMillions() {
    assertEquals("un millón de pesos", plain.format(1_000_000));
    assertEquals("dos millones de pesos", plain.format(2_000_000));
    assertEquals("mil millones de pesos", plain.format(1_000_000_000L));
    assertEquals("un billón de pesos", plain.format(1_000_000_000_000L));
    assertEquals("un millón un pesos", plain.format(1_000_001));
  }

  @Test
  void cents() {
    assertEquals(
        "mil doscientos cincuenta pesos con cincuenta centavos",
        plain.format(new BigDecimal("1250.50")));
    assertEquals("cero pesos con un centavo", plain.format(new BigDecimal("0.01")));
    assertEquals("un peso con veintiún centavos", plain.format(new BigDecimal("1.21")));
    assertEquals(
        "mil doscientos cincuenta pesos con 05/100",
        plain.withCentsAsFraction().format(new BigDecimal("1250.05")));
    assertEquals("diez pesos", plain.format(new BigDecimal("10.00")));
    assertThrows(IllegalArgumentException.class, () -> plain.format(new BigDecimal("1.005")));
  }

  @Test
  void notarialStyle() {
    assertEquals(
        "DOSCIENTOS CINCUENTA MILLONES DE PESOS M/CTE ($250.000.000,oo)",
        MoneyWords.notarial().format(250_000_000));
    assertEquals(
        "DOS MILLONES QUINIENTOS MIL PESOS M/CTE ($2.500.000,oo)",
        MoneyWords.notarial().format(2_500_000));
    assertEquals(
        "MIL DOSCIENTOS CINCUENTA PESOS CON CINCUENTA CENTAVOS M/CTE ($1.250,50)",
        MoneyWords.notarial().format(new BigDecimal("1250.50")));
    assertEquals("VEINTIÚN PESOS M/CTE ($21,oo)", MoneyWords.notarial().format(21));
  }

  @Test
  void otherOptions() {
    assertEquals(
        "Dos millones de pesos moneda corriente",
        plain.withCase(MoneyWords.Case.CAPITALIZED).withSuffix("moneda corriente").format(2_000_000));
    assertEquals("menos diez pesos", plain.format(-10));
    assertEquals("menos diez pesos (-$10,oo)", plain.withAmountInFigures().format(-10));
    assertEquals("$999,oo", MoneyWords.figures(false, 999, 0));
    assertEquals("$1.000,07", MoneyWords.figures(false, 1000, 7));
  }
}
