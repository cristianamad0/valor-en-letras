# valor-en-letras

[![CI](https://github.com/cristianamad0/valor-en-letras/actions/workflows/ci.yml/badge.svg)](https://github.com/cristianamad0/valor-en-letras/actions/workflows/ci.yml) [![Maven Central](https://img.shields.io/maven-central/v/io.github.cristianamad0/valor-en-letras)](https://central.sonatype.com/artifact/io.github.cristianamad0/valor-en-letras) [![Javadoc](https://www.javadoc.io/badge/io.github.cristianamad0/valor-en-letras.svg)](https://www.javadoc.io/doc/io.github.cristianamad0/valor-en-letras) [![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18333/badge)](https://www.bestpractices.dev/projects/18333)

Números y montos en **pesos colombianos** escritos en palabras, para facturas, cheques, contratos y escrituras. Java 17+, **sin dependencias**.

- Gramática de la RAE: "veintiún mil", "ciento un pesos", "un millón **de** pesos", "un millón quinientos mil pesos".
- Escala larga: "mil millones" (10⁹) y "billón" (10¹²), hasta 999.999 billones.
- Estilo notarial: `DOS MILLONES DE PESOS M/CTE ($2.000.000,oo)`.
- Centavos en palabras ("con cincuenta centavos") o en fracción ("con 50/100").

## Instalación

```xml
<dependency>
  <groupId>io.github.cristianamad0</groupId>
  <artifactId>valor-en-letras</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle: `implementation("io.github.cristianamad0:valor-en-letras:0.1.0")`

## Uso

```java
MoneyWords.pesos().format(2_500_000);
// "dos millones quinientos mil pesos"

MoneyWords.pesos().format(new BigDecimal("1250.50"));
// "mil doscientos cincuenta pesos con cincuenta centavos"

MoneyWords.notarial().format(250_000_000);
// "DOSCIENTOS CINCUENTA MILLONES DE PESOS M/CTE ($250.000.000,oo)"

MoneyWords.pesos()
    .withCase(MoneyWords.Case.CAPITALIZED)   // como en los cheques
    .withSuffix("moneda corriente")
    .withCentsAsFraction()
    .format(new BigDecimal("1000000.05"));
// "Un millón de pesos con 05/100 moneda corriente"

NumberWords.of(1234);         // "mil doscientos treinta y cuatro"
NumberWords.beforeNoun(21);   // "veintiún"
```

## Detalles

- Los montos aceptan máximo dos decimales; con más, lanza `IllegalArgumentException` en vez de redondear sin avisar.
- Los negativos empiezan con "menos".
- Solo género masculino ("veintiún pesos"). Para sustantivos femeninos ("veintiuna personas") abre un issue.

## Seguridad

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/cristianamad0/valor-en-letras/badge)](https://scorecard.dev/viewer/?uri=github.com/cristianamad0/valor-en-letras)

Cada semana y en cada cambio a `main`, [OpenSSF Scorecard](https://scorecard.dev) revisa las prácticas de seguridad del repositorio: permisos de los workflows, acciones fijadas, dependencias al día y política de seguridad, entre otras. El detalle queda en la pestaña *Security* de GitHub.

Además, [CodeQL](https://codeql.github.com) revisa el código y los workflows en cada pull request, las acciones están fijadas por SHA y [SECURITY.md](SECURITY.md) explica cómo reportar una vulnerabilidad.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: otras monedas (dólares, euros), género femenino, ordinales ("vigésimo primero").

## Licencia

[MIT](LICENSE)

---

## English

Numbers and Colombian peso amounts in Spanish words (RAE grammar, long scale, notarial "M/CTE ($2.000.000,oo)" style, cents in words or as a fraction). Java 17+, no dependencies.
