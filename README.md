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

Se han añadido bahías, ampliaciones de capacidad, campos de camuflaje, estado y recarga de escudos, cálculo de embestidas y algunos costes operativos. `ShipDesign` suma las ampliaciones de cada tipo y comprueba su límite; si tienen distintos niveles tecnológicos se usa el más alto como límite conjunto. La embestida devuelve los dados de daño calculados y marca la destrucción del atacante en una maniobra kamikaze; no resuelve tiradas.

`ShipDesign` calcula también la maniobrabilidad final (con jets y postquemador), el SOL final, el número de saltos, la duración de suministros, la carga interna y externa, los pasajeros y la vitalidad tras sus ampliaciones. `OperatingRules.overloadedPassengers(ShipDesign)` usa la carga interna ampliada para calcular los pasajeros hacinados.

También se modelan las penalizaciones atmosféricas, la limitación de tamaño para operar en agua y la protección que ofrece el atraque. La dirección aleatoria de un salto de emergencia la decide el consumidor: el manual no proporciona una tabla para determinarla.

Se han añadido los artilleros derivados de las armas instaladas, la habilidad fija de los estibadores, la paga y la iniciativa del capitán, el forzado de motores en combate, la esquiva, los usos con recargas del postquemador y los requisitos de detectabilidad y persistencia de minas.

Se han añadido las reglas de munición antiblindaje, blásteres antipersonal, cadencia superficial de mesones, misiles guiados, barridos balísticos, un Solo rayo tractor por objetivo, empuje hacia bahías, remolcado a media velocidad, calendario de escaneo táctico, código morse en convoy, categorías de parches y canibalización, y estadísticas de sondas y boyas.

También están modeladas la vitalidad crítica (`CriticalVitality`, con los cuatro penalizadores -10/-6/-3/-1 aplicados a los 4 últimos puntos de vitalidad del casco), la capa antifricción, la calibración temporal de escudos, las restricciones tácticas de los campos de camuflaje, el lanzamiento de torpedos a quemarropa, los impactos y detección de minas, el detonador quantum, la electrificación del casco, la evasión y persecución, las reparaciones sin herramientas y los parches del casco, los mapas de salto y Navicom, la calidad media de la tripulación, la penalización por media tripulación, las restricciones eclesiásticas de automatización, el alcance de las balizas de emergencia, el tiempo de evacuación, los pasajeros extra según `INT Carga`, el modificador por distancia de sensores, el movimiento silencioso, el ataque sorpresa, el forzado de motores y la llave de salto. Las tiradas y decisiones narrativas siguen correspondiendo al director de juego.

`ShipDesign` comprueba algunas dependencias y restricciones de los sistemas del catálogo (piloto de combate, campos incompatibles, blindajes civiles y tamaño para aterrizaje). También comprueba los límites conjuntos de motores mejorados, motor de salto y jets de maniobra, usando el nivel tecnológico más alto de las mejoras de cada tipo. Actualmente se reconocen por nombre y categoría: los equipos construidos manualmente con otros nombres no reciben esas comprobaciones. Se comprueba el coste dependiente del casco de armaduras, tren de aterrizaje, casco acuático y aerodinámico y proa reforzada; otras mejoras creadas para otro casco podrían conservar costes incorrectos.

También se incluyen perfiles tecnológicos de facciones (la capacidad y el carácter militar se proporcionan al crear el astillero), algunos sistemas de automatización, módulos de escape, misiles y campos de minas. El texto menciona ECM hasta nivel 6 pero su tabla llega a 8; se usa el valor de la tabla. Las categorías de astillero de sistemas bajo «otros» son aproximadas y requieren revisión.

La comprobación del 20% de armamento civil acepta explícitamente como base el precio total o los HP del casco, porque el manual no indica cuál emplear. `ShipDesign.validateWeaponLimit(basis)` la aplica cuando el consumidor elige la base; el constructor no la impone automáticamente para no inventar una interpretación. `ShipyardSchedule` contempla la capacidad compartida de construcciones simultáneas; para equipos comprados en otro astillero deben evaluarse sus capacidades por separado.

`MonitorHull` expone las estadísticas publicadas del monitor, separadamente de `Ship`: el manual no proporciona su DM, vitalidad, carga ni varias otras estadísticas, por lo que no se inventan y no puede integrarse en los cálculos que las requieren.

`SensorRules` integra los modificadores de distancia, ECM, campos de camuflaje y tratamientos de señal del casco según el tipo de sensor (luz frente a anomalías gravíticas), y `ShieldState` integra la calibración y el efecto de los campos sobre la resistencia y la actividad de los escudos.

En persecución, el vencedor cambia la distancia un punto por turno, independientemente de sus puntos de victoria. La penalización por reparar sin herramientas se aplica a la tirada, no a los éxitos ya obtenidos; el consumidor puede consultar `RepairProgress.toolDifficultyModifier`. El detonador expone sus dados de daño mediante `quantumDetonatorDamageDice`; su método de daño medio es solo una estimación que presupone siete puntos por dado.

Las mejoras de suministros sustituyen la duración estándar por la duración de su tabla; `supplyWeeks` usa cuatro semanas por mes y 52 por año como conversión aproximada. Los campos de minas requieren tres éxitos para detectarse y añaden su densidad como modificador a la tirada; el consumidor determina los éxitos de impacto y decide cuándo corresponde reducir la densidad.

Las estaciones no pueden maniobrar ni desplazarse en `ShipDesign`. El gel antifricción mitiga corrientes de aire, pero no sustituye la aerodinámica para evitar la penalización atmosférica. El campo temporal impone un -1 a maniobras y disparos de su tripulación y requiere una tirada adicional para impactar; esa penalización no se aplica a los demás campos.

**Pendiente:** completar los datos no publicados del manual (entre otros, estadísticas del monitor y sensores psíquicos) y sus datos ausentes (modificadores concretos de sensores psíquicos, efectos de daño de máquinas pensantes, NT de algunos equipos). No hay más fuentes disponibles; estos casos requieren aportación explícita de la mesa. Tampoco se resuelven automáticamente las tiradas de dados. Por tanto, todavía no es un generador completo de naves ni valida todas las restricciones de un diseño equipado. Las categorías de astillero para rayos tractores y señuelos se interpretan provisionalmente como propulsión y sensores respectivamente; el manual los clasifica en «otros».

Los cuatro penalizadores de vitalidad crítica se aplican a los 4 últimos puntos de vitalidad del casco (decisión del proyecto). El manual no incluye en su tabla los efectos de daño ligero, medio o serio de las máquinas pensantes; el consumidor debe resolver esos casos. No hay más fuentes disponibles para completar esos huecos.

Las bahías de construcción comprueban tamaño, tecnología del astillero de origen, personal y disponibilidad de suministros. La recuperación de piezas aplica el daño al grado previo del componente e indica si queda daño permanente o se obtienen repuestos. Para el daño de carga se usa la capacidad interna equipada; para las armas, los HP instalados. En las reparaciones, el consumidor indica si corresponde usar una tirada compartida: el manual no delimita qué clases cuentan como naves grandes.

El escaneo táctico registra un intento por nave y objetivo al comienzo del combate y limita su bonificación al primer turno. Los envíos distinguen carta, paquete físico y datos por radio; la tarifa tipada aplica un solo multiplicador por modalidad.

`NavigationRules.publishedTravelDays` devuelve las 140 celdas publicadas de la tabla de viaje; `travelDays` conserva la fórmula continua para otras distancias y velocidades. La tabla de armamento tiene una prueba parametrizada por fila. Los sensores psíquicos aplican su alcance publicado y requieren un sensor de apoyo para detectar personas; su modificador y su nivel de información siguen sin estar publicados.

Los jets de propulsión registran una sola activación por escena y conservan el daño entre escenas. `ShieldState.TurnCalibration` acumula las calibraciones de cada turno y las reinicia al siguiente. Los lanzamientos a quemarropa comprueban el turno de aproximación y los relés de boyas comprueban el alcance de cada tramo.

El diseño comprueba el ajuste al casco del equipo auxiliar de propulsión, suministros, piloto de combate, detonador y electrificación. `ShipDesign.supplyUpgrade()` devuelve el grado con su duración publicada. Las reparaciones de material recuperado respetan el grado de daño permanente; la canibalización y los nanoingenieros registran las piezas obtenidas o consumidas. La recarga del bláster de repetición distingue la ráfaga normal de la larga y limita los intentos a uno por turno.

El diseño calcula también la tripulación mínima y su nómina tras la automatización y la asignación de artilleros. Las pruebas comparan cada fila de blindajes, misiles y bombas con las tablas publicadas. El cargador rotatorio puede elegir un misil o bomba instalada; el uso de una bomba en vacío requiere asistencia con rayo tractor y su penalización concreta queda a criterio del director de juego. Los señuelos agotan una carga y afectan solo al turno de lanzamiento.

La resolución de escudos acepta la resistencia tirada, la calibración, el daño del generador y el campo activo. Con daño medio, tanto el máximo de vitalidad como la recarga se calculan sobre la capacidad reducida. Al devolver daño al casco, la armadura del casco se aplica aparte. También se comprueban los límites de alcance y nivel para trabar armas y los dos reintentos de escaneo tras una alerta de proximidad.

`FiringRules.surfaceAttack` distingue los bombardeos especificados, los que requieren proyectiles resistentes al calor y los no especificados o no permitidos. Los cañones de mesones ligeros, medios y pesados pueden bombardear la superficie (cadencia 1/4/6 turnos). Los nanoingenieros tiran un dado por punto de vitalidad perdido y consumen un parche por punto recuperado.
