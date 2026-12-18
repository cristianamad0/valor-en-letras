package io.github.cristianamad0.letras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de propiedades: cada regla se revisa con miles de números generados al azar, de todos
 * los tamaños, con una semilla fija para que cualquier falla se pueda repetir.
 */
class PropiedadesTest {

  private static final long SEMILLA = 20261218L;
  private static final int CASOS = 20_000;

  private static final Map<String, Long> PALABRAS = Map.ofEntries(
      Map.entry("cero", 0L), Map.entry("un", 1L), Map.entry("uno", 1L), Map.entry("dos", 2L),
      Map.entry("tres", 3L), Map.entry("cuatro", 4L), Map.entry("cinco", 5L), Map.entry("seis", 6L),
      Map.entry("siete", 7L), Map.entry("ocho", 8L), Map.entry("nueve", 9L), Map.entry("diez", 10L),
      Map.entry("once", 11L), Map.entry("doce", 12L), Map.entry("trece", 13L), Map.entry("catorce", 14L),
      Map.entry("quince", 15L), Map.entry("dieciséis", 16L), Map.entry("diecisiete", 17L),
      Map.entry("dieciocho", 18L), Map.entry("diecinueve", 19L), Map.entry("veinte", 20L),
      Map.entry("veintiún", 21L), Map.entry("veintiuno", 21L), Map.entry("veintidós", 22L),
      Map.entry("veintitrés", 23L), Map.entry("veinticuatro", 24L), Map.entry("veinticinco", 25L),
      Map.entry("veintiséis", 26L), Map.entry("veintisiete", 27L), Map.entry("veintiocho", 28L),
      Map.entry("veintinueve", 29L), Map.entry("treinta", 30L), Map.entry("cuarenta", 40L),
      Map.entry("cincuenta", 50L), Map.entry("sesenta", 60L), Map.entry("setenta", 70L),
      Map.entry("ochenta", 80L), Map.entry("noventa", 90L), Map.entry("cien", 100L),
      Map.entry("ciento", 100L), Map.entry("doscientos", 200L), Map.entry("trescientos", 300L),
      Map.entry("cuatrocientos", 400L), Map.entry("quinientos", 500L), Map.entry("seiscientos", 600L),
      Map.entry("setecientos", 700L), Map.entry("ochocientos", 800L), Map.entry("novecientos", 900L));

  /** Lee de vuelta el número escrito en palabras, sin usar la librería. */
  private static long leer(String texto) {
    String[] partes = texto.split(" ");
    int inicio = 0;
    long signo = 1;
    if (partes[0].equals("menos")) {
      signo = -1;
      inicio = 1;
    }
    long billones = 0;
    long millones = 0;
    long miles = 0;
    long grupo = 0;
    for (int i = inicio; i < partes.length; i++) {
      String palabra = partes[i];
      if (palabra.equals("y")) {
        continue;
      }
      switch (palabra) {
        case "mil" -> {
          miles += (grupo == 0 ? 1 : grupo) * 1_000;
          grupo = 0;
        }
        case "millón", "millones" -> {
          millones += (miles + grupo) * 1_000_000;
          miles = 0;
          grupo = 0;
        }
        case "billón", "billones" -> {
          billones = (millones + miles + grupo) * 1_000_000_000_000L;
          millones = 0;
          miles = 0;
          grupo = 0;
        }
        default -> {
          Long valor = PALABRAS.get(palabra);
          if (valor == null) {
            throw new AssertionError("palabra desconocida '" + palabra + "' en: " + texto);
          }
          grupo += valor;
        }
      }
    }
    return signo * (billones + millones + miles + grupo);
  }

  private static long numero(SplittableRandom azar) {
    int cifras = azar.nextInt(1, 19);
    long tope = 1;
    for (int i = 0; i < cifras; i++) {
      tope *= 10;
    }
    long valor = azar.nextLong(Math.min(tope, NumberWords.MAX + 1));
    return azar.nextInt(10) == 0 ? -valor : valor;
  }

  @Test
  void loQueEscribeSeLeeDeVueltaAlMismoNumero() {
    SplittableRandom azar = new SplittableRandom(SEMILLA);
    for (int i = 0; i < CASOS; i++) {
      long n = numero(azar);
      String palabras = NumberWords.of(n);
      assertEquals(n, leer(palabras), () -> n + " -> " + palabras);
      String antesDeNombre = NumberWords.beforeNoun(n);
      assertEquals(n, leer(antesDeNombre), () -> n + " -> " + antesDeNombre);
    }
  }

  @Test
  void escribeSoloPalabrasEnMinusculaConUnEspacioEntreEllas() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 1);
    for (int i = 0; i < CASOS; i++) {
      long n = numero(azar);
      String palabras = NumberWords.of(n);
      assertTrue(palabras.matches("[a-záéíóúñ]+( [a-záéíóúñ]+)*"), () -> n + " -> '" + palabras + "'");
      assertEquals(palabras, NumberWords.of(BigInteger.valueOf(n)), () -> "long y BigInteger con " + n);
    }
  }

  @Test
  void elValorEnPesosEsElMismoConEnterosYDecimales() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 2);
    MoneyWords pesos = MoneyWords.pesos();
    for (int i = 0; i < CASOS; i++) {
      long n = Math.abs(numero(azar));
      assertEquals(pesos.format(n), pesos.format(BigDecimal.valueOf(n)), () -> "pesos " + n);
      assertEquals(pesos.format(n), pesos.format(new BigDecimal(n + ".00")), () -> "pesos " + n + ".00");
      BigDecimal tresDecimales = new BigDecimal(n + "." + azar.nextInt(1, 10) + "0" + azar.nextInt(1, 10));
      assertThrows(IllegalArgumentException.class, () -> pesos.format(tresDecimales), () -> tresDecimales.toString());
    }
  }

  @Test
  void rechazaLoQueSePasaDelRango() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 3);
    for (int i = 0; i < CASOS; i++) {
      long fuera = azar.nextLong(NumberWords.MAX + 1, Long.MAX_VALUE);
      assertThrows(IllegalArgumentException.class, () -> NumberWords.of(fuera), () -> Long.toString(fuera));
      assertThrows(IllegalArgumentException.class, () -> NumberWords.of(-fuera), () -> Long.toString(-fuera));
    }
  }
}
