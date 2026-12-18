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

## Promesas y cómo se comprueban

Solo aparece aquí lo que una prueba o el build revisa. Las pruebas de propiedades generan miles de casos al azar con una semilla fija, así que si una falla, el mensaje trae el caso y se repite igual.

| Promesa | Cómo se comprueba |
| --- | --- |
| Lo que escribe se lee de vuelta al mismo número | `PropiedadesTest` trae un lector de números en palabras escrito aparte y lo aplica a 20.000 números al azar de 1 a 18 cifras, también negativos, con `of` y con `beforeNoun`. |
| Solo usa palabras en minúscula separadas por un espacio, y `long` y `BigInteger` dan el mismo texto | `PropiedadesTest`, con los mismos números. |
| En pesos, `1500` y `1500.00` dan el mismo texto, y más de dos decimales se rechaza | `PropiedadesTest`, con montos al azar. |
| Rechaza los números fuera de rango | `PropiedadesTest`, con números al azar por encima del máximo, positivos y negativos. |
| No trae dependencias | Se ve en `pom.xml`: la única dependencia es JUnit, y solo para las pruebas. |
| Funciona en Java 17 y 21 | CI compila y corre todas las pruebas en ambas versiones en cada cambio. |
| La cobertura no baja | JaCoCo mide líneas y ramas cubiertas; el build falla si quedan por debajo del piso fijado en `pom.xml`. La cifra de cada ejecución aparece en el resumen del job de CI. |
| Los casos conocidos dan el resultado esperado | 11 pruebas de ejemplo con valores escritos a mano. |

No cubren: las pruebas no revisan la ortografía contra una norma externa; el texto esperado de cada caso de ejemplo se escribió a mano.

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

What is tested: property-based tests over thousands of random inputs (fixed seed, so any failure can be replayed), plus example tests; CI on Java 17 and 21; a JaCoCo line and branch coverage floor that fails the build if coverage drops. Details in the Spanish table above.
