# SuperPollo - Modulo de ventas y cobros

## Descripcion

Este modulo permite registrar ventas, realizar cobros en efectivo,
generar tickets, consultar reportes y buscar productos por nombre
o categoria.

## Historias de usuario desarrolladas

- HU-02: Registro de ventas.
- HU-05: Cobros.
- HU-06: Generacion de tickets.
- HU-07: Reportes de ventas.
- HU-08: Busqueda de productos.

## Tecnologias utilizadas

- Java 17.
- Maven.
- Java Swing.
- SQLite.
- JUnit 5.
- Git y GitHub.

## Organizacion del codigo

- modelo: Clases que representan los datos del sistema.
- repositorio: Consultas y operaciones en la base de datos.
- servicio: Logica de ventas, carrito, cobros y tickets.
- vista: Interfaces graficas.
- configuracion: Conexion e inicializacion de la base de datos.

## Integracion con el inicio de sesion

La ventana de ventas recibe el identificador y el nombre
del usuario autenticado.

```java
import com.superpollo.vista.VentanaVentas;

new VentanaVentas(idUsuario, nombreUsuario).setVisible(true);
```

El identificador debe corresponder a un usuario registrado
en la base de datos.

No se debe utilizar un identificador fijo para las ventas.

## Integracion de reportes

Para abrir la ventana de reportes desde el menu principal:

```java
import com.superpollo.vista.VentanaReportes;

new VentanaReportes().setVisible(true);
```

El acceso a los reportes debe controlarse desde el modulo
de inicio de sesion y el menu principal.

## Base de datos

El modulo utiliza el archivo superpollo.db.

La estructura de las tablas se encuentra en:

src/main/resources/schema.sql

Los importes monetarios se almacenan en centavos en SQLite
y se manejan con BigDecimal en Java.

El registro de ventas y el descuento de existencias se realizan
dentro de una misma transaccion.

Si ocurre un error, se aplica rollback para evitar registros
incompletos.

## Pruebas automatizadas

Para ejecutar todas las pruebas:

```powershell
mvn clean test
```

Actualmente se tienen 25 pruebas automatizadas:

- 7 pruebas unitarias de CarritoService.
- 4 pruebas unitarias de Venta.
- 14 pruebas de integracion con SQLite.

Las pruebas de integracion utilizan una base de datos temporal
para no modificar la base de datos habitual.

## Pruebas de las interfaces

Para abrir la ventana de ventas de prueba:

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.PruebaVentanaVentas" "-Dexec.classpathScope=test"
```

Para abrir la ventana de reportes:

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.PruebaVentanaReportes" "-Dexec.classpathScope=test"
```

Estas pruebas manuales utilizan la base de datos habitual
si no se configura otra conexion.

## Consideraciones para la integracion

- Mantener la estructura de paquetes del proyecto.
- Utilizar la misma conexion a SQLite.
- No modificar las tablas sin comunicarlo al equipo.
- No subir superpollo.db ni la carpeta target a GitHub.
- Ejecutar las pruebas despues de integrar los modulos.
- No ejecutar CargarDatosPrueba sobre una base de datos real.

## Estado actual

Las funciones del modulo se encuentran desarrolladas y probadas
de manera independiente.

Queda pendiente la integracion con el inicio de sesion,
el menu principal y los modulos de los demas integrantes.

Rama de desarrollo: ventas-cobros.