# Biblioteca: sistema de préstamo de recursos

Parcial de Patrones de Diseño, Propuesta 5 (Biblioteca o préstamo de recursos).
Aplicación en Java 25 con versión por consola y versión con interfaz gráfica sencilla (Swing) sobre el mismo nucleo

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


