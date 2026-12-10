# SuperPollo - Modulo de ventas y cobros

> Sistema integrado: para instalar, configurar las bases de datos, iniciar sesión y ejecutar las pruebas completas, consultar el [README general](README.md). Las instrucciones de desarrollo independiente son históricas.

## Descripcion

Este modulo permite registrar ventas, realizar cobros en efectivo,
generar tickets, consultar reportes y buscar productos por nombre
o categoria.

El sistema permite trabajar con tres cajas que comparten el mismo
inventario mediante MariaDB.

Los productos se reservan al agregarlos al carrito para evitar
que diferentes cajas vendan las mismas existencias.

## Historias de usuario desarrolladas

- HU-02: Registro de ventas.
- HU-05: Cobros.
- HU-06: Generacion de tickets.
- HU-07: Reportes de ventas.
- HU-08: Busqueda de productos.

## Tecnologias utilizadas

- Java 17 o superior.
- Maven.
- Java Swing.
- MariaDB 11.4.
- MariaDB Connector/J.
- JUnit 5.
- Git y GitHub.

## Funcionalidades

- Registro de ventas de productos individuales y combos.
- Busqueda de productos por nombre y categoria.
- Carrito de compras independiente para cada caja.
- Reserva de existencias en tiempo real.
- Modificacion de cantidades reservadas.
- Eliminacion de articulos del carrito.
- Cancelacion de notas.
- Liberacion de existencias reservadas.
- Renovacion y expiracion de reservas.
- Cobros en efectivo y calculo del cambio.
- Generacion, consulta e impresion de tickets.
- Reportes de ventas por fecha y caja.
- Actualizacion automatica del catalogo.
- Proteccion contra cobros duplicados.
- Control de concurrencia entre cajas.

## Organizacion del codigo

- modelo: Clases que representan los datos del sistema.
- repositorio: Consultas, transacciones y operaciones en MariaDB.
- servicio: Logica de carrito, ventas, cobros y tickets.
- vista: Interfaces graficas desarrolladas con Java Swing.
- configuracion: Conexion y verificacion de la base de datos.

## Configuracion de MariaDB

La conexion predeterminada del modulo es:

jdbc:mariadb://127.0.0.1:3307/superpollo

La estructura de la base de datos se encuentra en:

src/main/resources/schema_mariadb.sql

Para crear la base de datos, ejecutar el archivo anterior desde
MariaDB utilizando una cuenta administrativa.

```sql
SOURCE src/main/resources/schema_mariadb.sql;
```

Se recomienda utilizar un usuario independiente para la aplicacion.

```sql
CREATE USER 'superpollo_app'@'localhost'
IDENTIFIED BY 'TU_CONTRASENA_SEGURA';

GRANT SELECT, INSERT, UPDATE, DELETE
ON superpollo.*
TO 'superpollo_app'@'localhost';
```

La contraseña debe sustituirse por una contraseña propia.

El usuario de la aplicacion no necesita permisos para crear
o eliminar tablas.

## Credenciales de conexion

Las credenciales se obtienen mediante variables de entorno
para evitar almacenar contraseñas dentro del codigo fuente.

En PowerShell ejecutar:

```powershell
$env:SUPERPOLLO_DB_USER = "superpollo_app"
```

```powershell
$env:SUPERPOLLO_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contrasena de MariaDB" -AsSecureString)).Password
```

Los comandos de Maven deben ejecutarse desde la misma terminal.

Si se abre una nueva terminal, puede ser necesario configurar
nuevamente las credenciales.

La direccion de conexion puede modificarse mediante la propiedad
superpollo.db.url cuando se utilice otro servidor o puerto.

## Datos de prueba

Los datos iniciales para desarrollo se encuentran en:

src/test/resources/datos_prueba_mariadb.sql

Los datos incluyen usuarios con hashes ficticios, cajas, categorías, productos, combos, inventario y movimientos iniciales. Consultar el README general para preparar bases independientes de pruebas o un catálogo de demostración descartable. No importar estos datos a una base funcional existente.

## Sistema de reservas

Cuando un cajero agrega un articulo al carrito, sus existencias
se reservan en la base de datos.

Las existencias disponibles se calculan restando las cantidades
reservadas vigentes al inventario fisico.

Cada reserva esta asociada a una caja y un usuario.

Las reservas tienen una vigencia de diez minutos y pueden
renovarse mientras se realizan operaciones sobre el carrito.

Cuando una reserva se cancela o expira, sus productos vuelven
a estar disponibles.

El inventario fisico solamente se descuenta al confirmar
la venta.

Los combos reservan las cantidades correspondientes de cada
uno de sus productos.

## Control de concurrencia

El sistema utiliza transacciones y bloqueos de registros
mediante SELECT FOR UPDATE para controlar las existencias.

Esto permite que varias cajas trabajen sobre el mismo
inventario sin reservar cantidades superiores a las disponibles.

Cada caja puede tener una reserva vigente a la vez.

Las operaciones sobre una reserva verifican el identificador
de la caja y del usuario propietario.

## Registro de ventas

La confirmacion de una venta se realiza mediante una sola
transaccion que incluye:

1. Validacion de la reserva.
2. Validacion del efectivo recibido.
3. Calculo del total y del cambio.
4. Verificacion del inventario.
5. Registro de la venta.
6. Registro de los detalles.
7. Descuento de existencias fisicas.
8. Registro de movimientos de inventario.
9. Cambio de estado de la reserva a COMPLETADA.
10. Confirmacion de la transaccion.

Si ocurre un error, se ejecuta rollback para evitar registros
incompletos y recuperar las existencias modificadas.

Una reserva completada no puede utilizarse para registrar
otra venta.

Los importes monetarios se almacenan mediante DECIMAL en
MariaDB y se manejan con BigDecimal en Java.

## Integracion con el inicio de sesion

La ventana de ventas recibe el identificador del usuario
autenticado, su nombre y el identificador de la caja asignada.

```java
import com.superpollo.vista.VentanaVentas;

new VentanaVentas(
    idUsuario,
    nombreUsuario,
    idCaja
).setVisible(true);
```

El usuario debe corresponder a un cajero activo registrado
en la base de datos.

La caja tambien debe existir y encontrarse activa.

No se deben utilizar identificadores fijos en la version
integrada del sistema.

Cada terminal debe utilizar la caja que le corresponda.

## Integracion de reportes

Para abrir la ventana de reportes desde el menu principal:

```java
import com.superpollo.vista.VentanaReportes;

new VentanaReportes().setVisible(true);
```

La ventana permite consultar todas las ventas, filtrar por
fechas y cajas, visualizar los ingresos y recuperar tickets.

El acceso a los reportes debe controlarse desde el modulo
de inicio de sesion y el menu principal.

## Base de datos para pruebas

Las pruebas automatizadas de integracion utilizan una base
independiente llamada superpollo_test.

Para preparar esta base, ejecutar como administrador:

```sql
SOURCE src/test/resources/schema_mariadb_test.sql;

GRANT SELECT, INSERT, UPDATE, DELETE
ON superpollo_test.*
TO 'superpollo_app'@'localhost';

SOURCE src/test/resources/trigger_rollback_test.sql;
```

El trigger permite provocar una falla controlada para
comprobar el rollback despues de realizar escrituras parciales.

Este trigger debe existir exclusivamente en superpollo_test.

Las pruebas eliminan y vuelven a cargar los datos de esta
base antes de cada escenario.

No se debe almacenar informacion real en superpollo_test.

## Pruebas automatizadas

Para ejecutar las pruebas unitarias:

```powershell
mvn clean test
```

Las pruebas de integracion se omiten cuando no se habilitan
expresamente.

Para ejecutar todas las pruebas, incluyendo las de MariaDB:

```powershell
mvn clean test "-Dsuperpollo.integration=true"
```

El módulo aporta 40 de las 43 pruebas automatizadas del sistema integrado:

- 8 pruebas unitarias de Venta.
- 8 pruebas unitarias de DetalleReserva.
- 6 pruebas unitarias de VentaService.
- 18 pruebas de integracion con MariaDB.

Las pruebas comprueban:

- Calculo de subtotales y cambio.
- Validaciones de datos.
- Registro de ventas.
- Descuento de inventario.
- Rechazo de pagos insuficientes.
- Proteccion contra cobros duplicados.
- Proteccion de reservas ajenas.
- Generacion de tickets.
- Consulta de reportes.
- Filtros por fecha.
- Catalogo de productos y categorias.
- Reservas simultaneas.
- Cobros simultaneos.
- Rollback despues de escrituras parciales.

Resultado histórico del módulo independiente:

Tests run: 40, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS

## Pruebas de las interfaces

Antes de ejecutar las interfaces de prueba:

```powershell
mvn test-compile
```

Para abrir una ventana de ventas:

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.PruebaVentanaVentas" "-Dexec.classpathScope=test"
```

Para abrir las tres cajas simultaneamente:

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.PruebaTresCajas" "-Dexec.classpathScope=test"
```

Para abrir la ventana de reportes:

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.PruebaVentanaReportes" "-Dexec.classpathScope=test"
```

Las pruebas manuales utilizan la base de desarrollo de manera
predeterminada.

Algunas pruebas manuales registran ventas y modifican las
existencias, por lo que no deben ejecutarse indiscriminadamente
sobre una base con informacion real.

## Consideraciones para la integracion

- Mantener la estructura de paquetes del proyecto.
- Utilizar MariaDB como base de datos compartida.
- Utilizar ConexionMariaDB para acceder a la base de datos.
- No almacenar contraseñas dentro del codigo fuente.
- No modificar las tablas sin comunicarlo al equipo.
- Respetar los bloqueos y transacciones del inventario.
- Verificar las existencias reservadas antes de realizar
  modificaciones administrativas del inventario.
- Utilizar los datos del usuario autenticado.
- Asignar correctamente las cajas.
- Restringir el acceso a reportes segun el rol del usuario.
- No subir la carpeta target a GitHub.
- No subir archivos locales de bases de datos.
- Ejecutar las pruebas despues de integrar los modulos.

## Estado actual

El módulo de ventas y cobros se integró con el login, el menú principal y los módulos de productos, inventario, usuarios y combos. Se verificó la operación de tres cajas y la persistencia de ventas, reservas y movimientos en MariaDB. Las 40 pruebas originales de ventas y reservas forman parte de las 43 pruebas aprobadas del sistema integrado.

## Ampliacion del catalogo

El catalogo de desarrollo cuenta con 30 productos individuales
distribuidos en cuatro categorias:

- Pollo: 10 productos.
- Helados: 6 productos.
- Botanas: 7 productos.
- Bebidas: 7 productos.

El archivo src/main/resources/ampliar_catalogo.sql permite
agregar los 26 productos adicionales, sus existencias iniciales
y sus movimientos de entrada.

Este archivo selecciona superpollo y utiliza IDs fijos. Solo debe ejecutarse en el escenario de demostración descrito en el README general, una sola vez después de cargar los datos originales de desarrollo. Se debe detener la ejecucion
y aplicar rollback si ocurre un error.

Se utilizo DBeaver para visualizar las tablas, consultar los
registros y generar el diagrama entidad-relacion.

Se comprobo el funcionamiento de los nuevos productos mediante
una venta, verificando el ticket, el cambio, el descuento de
existencias y los movimientos de salida.

La base de datos de pruebas automatizadas no fue modificada.

## Normalizacion de la base de datos

La base de datos se diseño considerando las tres primeras
formas normales.

### Primera forma normal

Las tablas cuentan con claves primarias y atributos atomicos.
Los productos de las ventas, reservas y combos se almacenan
en tablas de detalles independientes.

### Segunda forma normal

Los atributos no clave dependen de las claves candidatas
completas de sus respectivas tablas.

En reserva_productos, la cantidad depende de la combinacion
del identificador del detalle de reserva y del producto.

### Tercera forma normal

Se separaron las entidades de acuerdo con sus dependencias
funcionales y se eliminaron atributos redundantes.

Se eliminaron las siguientes columnas:

- ventas.subtotal
- ventas.cambio
- ventas.metodo_pago
- ventas.estado
- detalle_ventas.subtotal

Los subtotales y el cambio se calculan cuando son necesarios.
El pago en efectivo y el estado de venta completada se
representan mediante las reglas actuales del negocio.

Se conservaron los precios historicos, el total registrado
de cada venta y las existencias fisicas del inventario.

El total y las existencias representan redundancias
controladas entre tablas, necesarias para conservar los
importes historicos y controlar las operaciones concurrentes.

Se conservaron los usuarios responsables de los movimientos
de inventario, incluyendo aquellos que no estan asociados
a una venta.

### Verificacion

Se ejecutaron 40 pruebas automatizadas sin fallos ni errores.

Se verificaron las ventas, los reportes, el descuento de
existencias y la consistencia de los importes con la
estructura normalizada.
