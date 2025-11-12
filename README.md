# Examen 3 Programación Funcional

Proyecto para la materia Técnicas de Programación y Laboratorio.

Este repositorio contiene una pequeña aplicación en Java que carga registros de temperaturas desde un CSV, realiza análisis simples (promedios, extremos) y muestra resultados en una interfaz gráfica.

## Estructura del proyecto

- `data/temperaturas_app.csv` - Datos de ejemplo (CSV, encabezado: Ciudad,Fecha,Temperatura).
- `src/app/` - Código fuente Java organizado por paquetes:
  - `dto/` - Objetos de transferencia (parsers/DTOs).
  - `modelo/` - Clases del dominio (por ejemplo, `RegistroTemperatura`).
  - `repositorio/` - Acceso a datos (lectura del CSV).
  - `servicio/` - Lógica de negocio / análisis de temperaturas.
  - `ui/` - Interfaz gráfica (Swing) y componentes visuales.
  - `interfaces/` - Contratos y abstracciones (interfaces).

## Nombre del proyecto

Examen 3 Programación Funcional

## Qué hace la aplicación

- Lee un CSV con formato `Ciudad,Fecha,Temperatura`.
- Calcula promedios por ciudad, identifica máximos y mínimos y prepara datos para visualización.
- Muestra un gráfico de barras sencillo (Swing) con los resultados.

## Cómo se aplicaron los principios de POO

- Herencia: se puede extender una clase base para especializar comportamiento. (Ej.: si añadieras un repositorio en memoria `RepositorioMemoriaTemperaturas` podría extender una clase base común o implementar la misma interfaz y reutilizar utilidades).
- Polimorfismo: el mismo mensaje (llamada a un método definido en una interfaz) puede tener múltiples implementaciones. Por ejemplo, el servicio consume `Contratos.RepositorioTemperaturas` y no le importa si la implementación lee CSV o una base de datos; eso es polimorfismo por interfaz.
- Abstracción: se ocultan los detalles de implementación detrás de interfaces y clases con responsabilidades concretas (p. ej. `RepositorioCsvTemperaturas` abstrae cómo se lee el archivo).
- Encapsulamiento: cada objeto controla su estado y expone sólo lo necesario (métodos públicos), protegiendo sus campos internos (`private` / `final`).

Estas ideas se usaron para diseñar `modelo`, `repositorio`, `servicio` y `ui` como capas separadas y con responsabilidades claras.

## Aplicación de SOLID

- Single Responsibility (SRP): cada clase tiene una única responsabilidad: lectura de CSV, transformación DTO, lógica de análisis o presentación UI.
- Open/Closed (OCP): se usa una interfaz para el repositorio; es posible añadir otra fuente de datos (BD, API) sin modificar consumidores.
- Liskov Substitution (LSP): las implementaciones del repositorio siguen el contrato definido por la interfaz `Contratos.RepositorioTemperaturas`.
- Interface Segregation (ISP): las interfaces están diseñadas para ser pequeñas y específicas (ej.: contrato de repositorio, contrato de servicio).
- Dependency Inversion (DIP): los componentes de alto nivel (`ServicioAnalisisTemperaturasImpl`) dependen de abstracciones (`Contratos.RepositorioTemperaturas`) y no de implementaciones concretas.

### SOLID — descripción letra por letra

- S = Single Responsibility Principle (Principio de Responsabilidad Única)
  - Cada clase debe tener una sola responsabilidad o motivo de cambio. En este proyecto, por ejemplo, `RepositorioCsvTemperaturas` sólo lee CSV; `ServicioAnalisisTemperaturasImpl` sólo contiene la lógica de análisis.

- O = Open/Closed Principle (Principio Abierto/Cerrado)
  - Las entidades deben estar abiertas a extensión pero cerradas a modificación. Diseñamos interfaces (contratos) para poder extender funcionalidades (nuevos repositorios) sin tocar el código cliente.

- L = Liskov Substitution Principle (Principio de Sustitución de Liskov)
  - Las subclases/implementaciones deben ser sustituibles por sus tipos base sin alterar el correcto funcionamiento del programa. Si sustituyes el repositorio CSV por otro repositorio que implemente la misma interfaz, el servicio seguirá funcionando.

- I = Interface Segregation Principle (Principio de Segregación de Interfaces)
  - Preferir varias interfaces específicas en lugar de una única interfaz general. Las clases dependen sólo de los métodos que realmente usan.

- D = Dependency Inversion Principle (Principio de Inversión de Dependencias)
  - Los módulos de alto nivel no deben depender de módulos de bajo nivel; ambos deben depender de abstracciones. El servicio depende de la interfaz del repositorio, no de su implementación concreta.

## Programación funcional (cómo y dónde se usó)

- Uso de Streams y operaciones inmutables para filtrar y agrupar datos (por ejemplo, cuando se calculan promedios por ciudad).
- Las funciones pequeñas y puras en servicios para transformar datos (parseo, conversión de formatos) facilitan pruebas y razonamiento.
- En general, el análisis de datos se realiza con transformaciones encadenadas (map/filter/reduce) cuando corresponde.

### Ejemplos prácticos: filter, map, sort, collect (Java Streams)

Estos ejemplos muestran cómo procesar una colección `List<RegistroTemperatura>` usando Streams en Java para filtrar, transformar, ordenar y recolectar resultados.

```java
// Imports útiles
// import java.util.*;
// import java.util.stream.*;

// 1) Filtrar registros por ciudad (p. ej. "Bogotá")
List<RegistroTemperatura> filtrados = registros.stream()
  .filter(r -> "Bogotá".equalsIgnoreCase(r.getCiudad()))
  .collect(Collectors.toList());

// 2) Mapear a solo las temperaturas (Double) y calcular promedio
OptionalDouble promedio = registros.stream()
  .filter(r -> "Medellín".equalsIgnoreCase(r.getCiudad()))
  .mapToDouble(RegistroTemperatura::getTemperatura)
  .average();

// 3) Ordenar por fecha y recolectar en lista
List<RegistroTemperatura> ordenados = registros.stream()
  .sorted(Comparator.comparing(RegistroTemperatura::getFecha))
  .collect(Collectors.toList());

// 4) Mapear a DTO con ciudad y temperatura y recolectar en lista
List<PromedioCiudadDTO> dtos = registros.stream()
  .map(r -> new PromedioCiudadDTO(r.getCiudad(), r.getTemperatura()))
  .collect(Collectors.toList());

// 5) Agrupar por ciudad y calcular promedio por ciudad
Map<String, Double> promedioPorCiudad = registros.stream()
  .collect(Collectors.groupingBy(
    RegistroTemperatura::getCiudad,
    Collectors.averagingDouble(RegistroTemperatura::getTemperatura)
  ));

// 6) Filtrar un rango de fechas (por ejemplo entre fechaInicio y fechaFin)
List<RegistroTemperatura> rango = registros.stream()
  .filter(r -> !r.getFecha().isBefore(fechaInicio) && !r.getFecha().isAfter(fechaFin))
  .collect(Collectors.toList());

/*
Explicación rápida:
- filter: selecciona elementos que cumplen una condición (predicado).
- map / mapToDouble: transforma cada elemento a otro valor o tipo.
- sorted: ordena la secuencia según un Comparator.
- collect: termina la operación de stream y recolecta el resultado en una colección o estructura (List, Map, etc.).
*/
```

Estos fragmentos pueden incorporarse en el servicio de análisis para implementar cálculos por rango, agrupaciones y preparación de datos para la UI.

## Casos de uso implementados

1. Cargar todas las temperaturas desde CSV.
2. Calcular promedio de temperatura por ciudad.
3. Obtener fecha y valor de temperatura máximo y mínimo por ciudad.
4. Mostrar resultados en un gráfico de barras simple.

## Manejo de errores y supuestos

- El CSV se asume con encabezado y con codificación UTF-8.
- Líneas inválidas (fecha mal formada, número inválido) se ignoran y se continúa la lectura.
- Si no hay datos para un rango solicitado, la aplicación debe mostrar un mensaje de alerta al usuario (esto se implementa en el servicio/UI).

## Screenshots

- Evidencia 1 - Pantalla principal inicial:

Breve descripción: las imágenes en `src/doc/` muestran ejemplos de la interfaz y resultados: pantalla principal, carga de gráficos, y casos de búsqueda con y sin datos para verificar el comportamiento de la aplicación.

- Evidencia 1 - Pantalla principal inicial:

  ![Pantalla principal inicial](src/doc/1.png)

- Evidencia 2 - Carga de los graficos por ciudades:

  ![Carga de los graficos por ciudades](src/doc/2.png)

- Evidencia 3 - Prueba de busqueda de temperaturas extremas (sin datos):

  ![Prueba de busqueda de temperaturas extremas (sin datos)](src/doc/3.png)

- Evidencia 4 - Prueba de busqueda de temperaturas extremas (con datos):

  ![Prueba de busqueda de temperaturas extremas (con datos)](src/doc/4.png)


---