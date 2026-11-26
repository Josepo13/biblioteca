# Biblioteca: sistema de préstamo de recursos

Parcial de Patrones de Diseño, Propuesta 5 (Biblioteca o préstamo de recursos).
Aplicación en Java 25 con versión por consola y versión con interfaz gráfica sencilla (Swing) sobre el **mismo núcleo**.

## Requisitos

* Java 25 o superior (JDK).
* Maven 3.8 o superior (opcional; abajo hay una forma sin Maven).

## Compilar y probar

```bash
mvn clean test          # compila y ejecuta las pruebas unitarias (JUnit 5)
mvn clean package       # genera target/biblioteca-1.0.jar
```

## Ejecutar

```bash
# Consola
java -cp target/classes biblioteca.Main --demo

# Interfaz gráfica
java -cp target/classes biblioteca.Main gui --demo
```

Opciones (en cualquier orden):

| Opción | Efecto |
|---|---|
| `consola` (por defecto) o `gui` | Elige la interfaz. |
| `--demo` | Si no hay datos guardados, carga recursos y usuarios de ejemplo. |
| `--json` | Guarda en un archivo JSON en lugar de varios CSV. |

Los datos se guardan al salir (opción 0 en la consola o botón «Guardar datos» en la interfaz) en la carpeta `datos/`, que se puede cambiar con `-Dbiblioteca.datos=ruta`. Los avisos de la lista de espera quedan en `datos/avisos.log`.

En consolas de Windows, si las tildes se ven mal, ejecute antes `chcp 65001`.

### Sin Maven

```bash
mkdir out
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out biblioteca.Main --demo
```

## Recorrido sugerido para la demostración

La fecha del sistema es simulada (opción 10 en la consola, botones «+1 día», «+7 días» y «+30 días» en la interfaz) para poder mostrar multas sin esperar.

1. Prestar `L001` a `U001`.
2. Intentar prestar `L001` a `U004`: se rechaza porque está prestado. Ponerlo en la lista de espera.
3. Intentar prestar `E001` a `U003` (externo): se rechaza por su perfil.
4. Avanzar 20 días y devolver `L001`: se genera la multa y se avisa a `U004`.
5. Cambiar la política de multa a `TOPE` y repetir con otro préstamo.
6. Abrir la interfaz gráfica y comprobar que ve el mismo estado.

## Funcionalidades implementadas

| Área | Funcionalidad | Requisitos |
|---|---|---|
| Catálogo | Agregar, listar y buscar libros, revistas y equipos; catálogo único | RF-01, RF-02, RF-03 |
| Usuarios | Estudiante, docente y externo con límites y privilegios propios; cambio de perfil | RF-04, RF-05 |
| Préstamos | Prestar, renovar y devolver con validaciones; plazo y renovaciones por tipo | RF-06 a RF-09 |
| Multas | Tres políticas intercambiables (fija, progresiva, con tope), cambio en ejecución, consulta y pago | RF-10, RF-11, RF-12 |
| Lista de espera | Ponerse en fila, salir, aviso al primero y reserva por 2 días | RF-13, RF-14, RF-15 |
| Avisos | Consola, ventana, archivo de registro y correo simulado | RF-16 |
| Historial y reportes | Historial por usuario y por recurso; más solicitados; préstamos por perfil; multas por periodo | RF-17, RF-18, RF-19 |
| Persistencia | CSV o JSON al cerrar y al abrir | RF-20 |
| Interfaces | Consola con todas las operaciones; interfaz gráfica con las principales | RF-21, RF-22 |

### Reglas de negocio

| Perfil | Préstamos simultáneos | Plazo extra | Equipos |
|---|---|---|---|
| Estudiante | 3 | 0 días | Sí |
| Docente | 6 | 7 días | Sí |
| Externo | 1 | 0 días | No |

| Recurso | Plazo | Renovaciones |
|---|---|---|
| Libro | 14 días | 2 |
| Revista | 7 días | 1 |
| Equipo | 3 días | 1 |

* Para prestar se revisa: privilegios del perfil, disponibilidad, reserva de otro usuario, límite de préstamos y multas pendientes.
* No se renueva un préstamo vencido ni uno que tenga usuarios esperando.
* Políticas de multa: **FIJA** 1000 pesos por día; **PROGRESIVA** 500 por día los días 1 a 3, 1000 los días 4 a 7 y 2000 desde el día 8; **TOPE** 1000 por día con máximo de 10000.
* Si el primero de la fila no recoge el recurso en 2 días, la reserva pasa al siguiente.

## Estructura de paquetes y patrones

```
biblioteca
├── Main, DatosDemo
├── modelo         Recurso y fábricas (Factory Method), Catalogo (Singleton), Usuario y perfiles (Strategy)
├── politicas      PoliticaMulta y sus tres implementaciones (Strategy)
├── avisos         ListaEspera (Subject), AvisoObserver y avisos de archivo y correo (Observer)
├── persistencia   Almacenamiento (interfaz), CSV y JSON
├── servicios      BibliotecaFacade (Facade), ServicioPrestamos, ServicioMultas, ServicioReportes
├── consola        ConsolaApp y AvisoConsola
└── gui            VentanaPrincipal y AvisoVentana
```

| Patrón | Categoría | Dónde está |
|---|---|---|
| Singleton | Creacional | `modelo.Catalogo` |
| Factory Method | Creacional | `modelo.RecursoFactory` y sus subclases |
| Strategy | Comportamiento | `politicas.PoliticaMulta` y `modelo.PerfilUsuario` |
| Observer | Comportamiento | `avisos.ListaEspera` y `avisos.AvisoObserver` |
| Facade | Estructural | `servicios.BibliotecaFacade` |

El núcleo (`modelo`, `politicas`, `avisos`, `persistencia`, `servicios`) no importa Swing ni escribe en pantalla. Los avisos que dependen de una interfaz (`AvisoConsola`, `AvisoVentana`) viven en el paquete de esa interfaz y se registran como observadores al arrancar.

## Cómo extender el sistema (cambio de requisito)

| Cambio | Qué se agrega |
|---|---|
| Nuevo tipo de recurso | Una subclase de `Recurso`, una subclase de `RecursoFactory` y `RegistroFabricas.registrar(...)` |
| Nuevo perfil de usuario | Una clase que implemente `PerfilUsuario` y `RegistroPerfiles.registrar(...)` |
| Nueva política de multa | Una clase que implemente `PoliticaMulta` y `fachada.registrarPoliticaMulta(...)` |
| Nuevo medio de aviso | Una clase que implemente `AvisoObserver` y `fachada.registrarAviso(...)` |
| Otro formato de archivo | Una clase que implemente `Almacenamiento` y elegirla en `Main` |

`src/test/java/biblioteca/ExtensibilidadTest.java` muestra los cuatro primeros casos funcionando sin modificar clases existentes.

## Pruebas

68 pruebas unitarias con JUnit 5. Cada patrón tiene las suyas:

| Patrón | Pruebas |
|---|---|
| Singleton | `CatalogoTest` |
| Factory Method | `RecursoFactoryTest` |
| Strategy | `PoliticaMultaTest`, `PerfilUsuarioTest` |
| Observer | `ListaEsperaTest` |
| Facade (flujo completo) | `BibliotecaFacadeTest`, `ConsolaAppTest` |
| Persistencia | `AlmacenamientoTest` |
| Extensibilidad | `ExtensibilidadTest` |

## Diagramas y documento de diseño

* `docs/uml/`: fuentes PlantUML (`.puml`) y las imágenes (`png/`).
* `docs/Documento_de_diseno.docx`: documento de diseño.
