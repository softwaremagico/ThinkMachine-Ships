# Think Machine Ships

[![Maven tests](https://github.com/softwaremagico/ThinkMachine-Ships/actions/workflows/maven.yml/badge.svg)](https://github.com/softwaremagico/ThinkMachine-Ships/actions/workflows/maven.yml)

Proyecto Maven independiente, organizado como ThinkMachine-4E: POM agregador y módulo Java `think-machine-rules`. Usa Java 17 y TestNG. Licencia GPL-3.0.

```sh
mvn test
```

## Alcance actual

Implementa las tablas básicas de las seis clases desde lanzadera hasta titán, niveles tecnológicos 4–8, cascos civiles y militares, modificadores de estaciones, esclusas, coste de combustible de salto y capacidades básicas de astilleros (construcción, instalación, reparación y tiempo). Incluye un catálogo parcial de mejoras, sensores, armaduras, escudos y armas, supertecnología y cálculo de HP y precio de diseños. La API está en `com.softwaremagico.tm.ships`.

El manual no especifica redondeos para los modificadores de pasajeros, carga, vitalidad, HP o tiempo: se conservan los valores fraccionarios. Se interpreta el incremento militar del multiplicador de precio como **+0,5**, y los modificadores de estación se aplican sobre los valores civiles o militares. El tiempo de construcción requiere que el consumidor facilite los HP ajustados para supertecnología.

Incluye también requisitos y salarios básicos de tripulación, límites de automatización, localizaciones de impacto y tablas de daño y reparación, además de cálculos básicos de sensores, navegación y transporte. Para el mínimo de tripulación automatizada se redondea hacia arriba, pues no puede haber fracciones de tripulante. El cálculo de tiempo de viaje usa la fórmula continua subyacente a la tabla, cuyos valores impresos están redondeados de forma irregular.

La automatización detallada sustituye primero estibadores y después navegantes; `SystemEffects` expone los efectos indicados por el grado de daño, sin mantener automáticamente el estado de una nave en combate.

Se han añadido bahías, ampliaciones de capacidad, campos de camuflaje, estado y recarga de escudos, cálculo de embestidas y algunos costes operativos. `ShipDesign` suma las ampliaciones de cada tipo y comprueba su límite; si tienen distintos niveles tecnológicos se usa el más alto como límite conjunto. La embestida devuelve los dados de daño calculados, no destruye automáticamente al atacante kamikaze ni resuelve tiradas.

`ShipDesign` comprueba algunas dependencias y restricciones de los sistemas del catálogo (piloto de combate, campos incompatibles, blindajes civiles y tamaño para aterrizaje). Actualmente se reconocen por nombre y categoría: los equipos construidos manualmente con otros nombres no reciben esas comprobaciones. Se comprueba el coste dependiente del casco de armaduras, tren de aterrizaje, casco acuático y aerodinámico y proa reforzada; otras mejoras creadas para otro casco podrían conservar costes incorrectos.

También se incluyen perfiles tecnológicos de facciones (la capacidad y el carácter militar se proporcionan al crear el astillero), algunos sistemas de automatización, módulos de escape, misiles y campos de minas. El texto limita ECM a nivel 6 aunque su tabla llega a 8; se usa el límite textual. Las categorías de astillero de sistemas bajo «otros» son aproximadas y requieren revisión.

La comprobación opcional del 20% de armamento civil acepta explícitamente como base el precio total o los HP del casco, porque el manual no indica cuál emplear. No se aplica automáticamente. `ShipyardSchedule` contempla la capacidad compartida de construcciones simultáneas; para equipos comprados en otro astillero deben evaluarse sus capacidades por separado.

`MonitorHull` expone las estadísticas publicadas del monitor, separadamente de `Ship`: el manual no proporciona su DM, vitalidad, carga ni varias otras estadísticas, por lo que no se inventan y no puede integrarse en los cálculos que las requieren.

**Pendiente:** completar el catálogo y la validación de mejoras y armas, efectos y requisitos entre sistemas, navegación, sensores, combate y el resto de reglas del manual. Por tanto, todavía no es un generador completo de naves ni valida todas las restricciones de un diseño equipado. Las categorías de astillero para rayos tractores y señuelos se interpretan provisionalmente como propulsión y sensores respectivamente; el manual los clasifica en «otros».
