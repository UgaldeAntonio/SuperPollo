# SuperPollo

Sistema de punto de venta y administración para una pollería, desarrollado en Java con interfaces Swing y persistencia en MariaDB. Los tres módulos del equipo se integran mediante un inicio de sesión y un menú principal con permisos por rol.

El sistema permite operar tres cajas con un inventario compartido. Las existencias se reservan al agregar productos o combos al carrito y se descuentan al confirmar el cobro en efectivo.

## Funcionalidades

- Ventas y cobros: búsqueda por nombre y categoría, carrito, reservas, cancelación de notas, cálculo del cambio, tickets y reportes por fecha y caja.
- Productos e inventario: registro, consulta, edición y baja lógica de productos, entradas y salidas, stock mínimo e historial de movimientos.
- Usuarios y combos: autenticación, permisos, administración de usuarios, registro de combos, activación, desactivación y vigencia opcional.
- Integración: menú principal, conexión centralizada y registro automático del usuario responsable de los movimientos administrativos.

## Permisos

| Módulo | Administrador | Cajero |
|---|---|---|
| Ventas y cobros | No | Sí |
| Productos | Administración | Solo consulta |
| Inventario | Sí | No |
| Combos | Sí | No |
| Reportes | Sí | No |
| Usuarios | Sí | No |

## Requisitos

- JDK 17 o superior.
- Apache Maven.
- MariaDB 11.4 (versión utilizada en el desarrollo).
- Git, si se descarga el proyecto mediante clonación.
- PowerShell para los ejemplos de Windows.

Verificar las herramientas desde la raíz del proyecto:

```powershell
java -version
mvn -version
git --version
```

## Instalación de la base funcional

La configuración local utilizada durante el desarrollo es:

| Parámetro | Valor |
|---|---|
| Servidor | `127.0.0.1` |
| Puerto | `3307` |
| Base de datos | `superpollo` |
| Usuario de conexión | `superpollo_app` |
| URL JDBC | `jdbc:mariadb://127.0.0.1:3307/superpollo` |

Si MariaDB utiliza otro puerto, adaptar los comandos y la URL de conexión. Para tres computadoras distintas, todas las cajas deben conectarse al mismo servidor y no a bases locales separadas.

### 1. Crear las tablas

Iniciar MariaDB y abrir su cliente con una cuenta administrativa. Desde la raíz del proyecto, en Windows, si MariaDB está instalado en la ruta utilizada durante el desarrollo:

```powershell
& "C:\Program Files\MariaDB 11.4\bin\mariadb.exe" -h 127.0.0.1 -P 3307 -u root -p
```

En la consola de MariaDB:

```sql
SOURCE src/main/resources/schema_mariadb.sql;
USE superpollo;
SHOW TABLES;
```

El esquema actual crea las 14 tablas y ya incorpora los cambios de normalización del proyecto. No se debe ejecutar `migracion_3fn.sql` sobre una instalación nueva. Ese archivo es histórico y está destinado únicamente a migrar la estructura anterior, previa comprobación de restricciones y respaldo.

### 2. Crear el usuario de conexión

En la consola de MariaDB, utilizando una cuenta administrativa:

```sql
CREATE USER 'superpollo_app'@'localhost'
IDENTIFIED BY 'TU_CONTRASENA_SEGURA';

GRANT SELECT, INSERT, UPDATE, DELETE
ON superpollo.* TO 'superpollo_app'@'localhost';
```

Sustituir el texto de ejemplo por una contraseña propia. Si el usuario ya existe, conservar su configuración y verificar sus permisos, en lugar de crearlo nuevamente. Para una instalación en red se necesita configurar el acceso desde los equipos autorizados; no abrir MariaDB indiscriminadamente a Internet.

Salir del cliente con `EXIT;`.

### 3. Configurar la conexión y el administrador inicial

En PowerShell, desde la raíz del proyecto:

```powershell
$env:SUPERPOLLO_DB_URL = "jdbc:mariadb://127.0.0.1:3307/superpollo"
$env:SUPERPOLLO_DB_USER = "superpollo_app"
$env:SUPERPOLLO_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contrasena de MariaDB" -AsSecureString)).Password
```

En la primera ejecución, si todavía no existe `admin`, configurar además una contraseña de al menos 12 caracteres y que no esté formada únicamente por espacios:

```powershell
$env:SUPERPOLLO_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contrasena inicial del administrador" -AsSecureString)).Password
```

La inicialización crea los roles Administrador y Cajero, las tres cajas y el usuario `admin` si faltan. La contraseña inicial se almacena como hash y no reemplaza la de un administrador existente. Los cajeros se crean desde el módulo Usuarios; no se crean automáticamente con contraseñas predeterminadas.

La contraseña del administrador de SuperPollo es distinta de la contraseña de conexión de MariaDB. Las variables de entorno de PowerShell deben configurarse en cada sesión donde sean necesarias y no deben guardarse en el código ni en Git.

## Ejecución

Desde la misma terminal:

```powershell
mvn compile exec:java "-Dexec.mainClass=com.superpollo.Main" "-Dsuperpollo.caja=1"
```

También se puede usar el script compatible con el módulo de productos e inventario, que ahora inicia el login general:

```powershell
.\iniciar-productos-inventario.ps1
```

El script solicita la contraseña de MariaDB y utiliza la configuración local predeterminada. En la primera ejecución también debe estar configurada `SUPERPOLLO_ADMIN_PASSWORD` si el administrador aún no existe. Si PowerShell bloquea la ejecución de scripts locales de confianza, se puede habilitar temporalmente en la sesión actual:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy RemoteSigned
```

## Preparación del catálogo

Una base recién creada contiene las tablas, pero no el catálogo comercial. La inicialización crea roles, cajas y el administrador, no categorías, productos ni existencias.

Para una instalación nueva de uso normal, desde MariaDB y después de crear el esquema, registrar las categorías iniciales (solo una vez):

```sql
USE superpollo;
INSERT INTO categorias (nombre) VALUES ('Pollo'), ('Helados'), ('Botanas'), ('Bebidas');
```

Iniciar sesión como administrador y crear los cajeros desde Usuarios, registrar los productos desde Productos, sus existencias desde Inventario y los combos desde Combos. Los movimientos administrativos quedan asociados al usuario autenticado.

### Catálogo de demostración (opcional)

Los archivos `src/test/resources/datos_prueba_mariadb.sql` y `src/main/resources/ampliar_catalogo.sql` fueron utilizados para preparar un catálogo de desarrollo. El primero contiene cuatro categorías, cuatro productos, dos combos, tres cajeros con hashes ficticios, tres cajas y movimientos iniciales. El segundo agrega 26 productos con existencias y movimientos.

No importar los datos de prueba a una base funcional con registros existentes. Para reproducir el catálogo de demostración, únicamente en una instalación local descartable con `superpollo` recién creada y sin datos, antes de iniciar la aplicación por primera vez:

```sql
USE superpollo;
SOURCE src/test/resources/datos_prueba_mariadb.sql;
SOURCE src/main/resources/ampliar_catalogo.sql;
```

Ejecutar cada archivo una sola vez y revisar el resultado del primero antes de continuar. Si aparece un error, detener la carga y ejecutar `ROLLBACK;` si la transacción sigue abierta; comprobar el estado antes de reintentar. La ampliación selecciona explícitamente `superpollo` y utiliza categorías con ID 1–4 y el usuario ID 1 para los movimientos; no es una carga genérica para otras bases. Los tres cajeros de prueba no pueden autenticarse con `HASH_PRUEBA`: iniciar como administrador, establecer sus contraseñas desde Usuarios y solo entonces iniciar sesión como cajero. Los movimientos históricos de carga están atribuidos al usuario de prueba 1, no al administrador que se crea después.

Esta secuencia se deduce de los scripts revisados; no se ha repetido aún como instalación completa en otra computadora.

## Operación de las tres cajas

Abrir una instancia por caja, configurando la conexión al mismo servidor MariaDB en cada terminal. Utilizar un cajero activo distinto para las pruebas de cada caja.

```powershell
mvn compile exec:java "-Dexec.mainClass=com.superpollo.Main" "-Dsuperpollo.caja=1"
```

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.Main" "-Dsuperpollo.caja=2"
```

```powershell
mvn exec:java "-Dexec.mainClass=com.superpollo.Main" "-Dsuperpollo.caja=3"
```

Las reservas tienen una vigencia de diez minutos y se pueden renovar durante las operaciones del carrito. Las reservas activas reducen las existencias disponibles sin modificar el stock físico hasta que se confirma la venta. La cancelación o expiración libera las cantidades reservadas. Los combos reservan las unidades de sus componentes.

## Organización del proyecto

```text
SuperPollo/
├── pom.xml
├── iniciar-productos-inventario.ps1
├── README.md
├── README-ventas-cobros.md
├── README-productos-inventario.md
├── README-usuarios-combos.md
└── src/
    ├── main/
    │   ├── java/com/superpollo/
    │   │   ├── Main.java
    │   │   ├── configuracion/
    │   │   ├── modelo/
    │   │   ├── repositorio/
    │   │   ├── servicio/
    │   │   └── vista/
    │   └── resources/
    └── test/
        ├── java/
        └── resources/
```

| Paquete | Responsabilidad |
|---|---|
| `configuracion` | Conexión, inicialización y configuración de cajas. |
| `modelo` | Entidades y reglas de los datos. |
| `repositorio` | Consultas, transacciones y persistencia. |
| `servicio` | Lógica de negocio, autenticación y validaciones. |
| `vista` | Interfaces gráficas y navegación. |

`Main.java` es el punto de entrada general. `ProductosInventarioApp.java` se conserva como punto de entrada compatible y redirige al mismo inicio de sesión. `ConexionMariaDB` centraliza la conexión; `ConexionBD` delega en ella.

## Base de datos

El esquema utiliza InnoDB, claves primarias y foráneas, restricciones de integridad y una estructura de 14 tablas organizada con criterios de tercera forma normal (3FN). El stock físico y los totales históricos se conservan como redundancias controladas para facilitar las operaciones y preservar los importes registrados.

Las tablas son: `roles`, `usuarios`, `cajas`, `categorias`, `productos`, `inventario`, `combos`, `combo_detalle`, `reservas`, `detalle_reservas`, `reserva_productos`, `ventas`, `detalle_ventas` y `movimientos_inventario`.

La confirmación de ventas utiliza una transacción que registra la venta, sus detalles, las salidas de inventario y la finalización de la reserva. Ante un error se ejecuta rollback. Los bloqueos de registros ayudan a evitar que las cajas reserven existencias superiores a las disponibles.

## Pruebas automatizadas

Las pruebas deben utilizar bases independientes de la base funcional:

| Base | Uso | Usuario local |
|---|---|---|
| `superpollo_test` | Integración de ventas | `superpollo_app` |
| `superpollo_test_3fn` | Productos e inventario | `superpollo_test_app` |

Para preparar la estructura de ventas, desde una cuenta administrativa en MariaDB:

```sql
SOURCE src/test/resources/schema_mariadb_test.sql;
GRANT SELECT, INSERT, UPDATE, DELETE
ON superpollo_test.* TO 'superpollo_app'@'localhost';
USE superpollo_test;
SOURCE src/test/resources/trigger_rollback_test.sql;
```

El trigger de fallo controlado pertenece exclusivamente a `superpollo_test`. Las pruebas de integración eliminan y vuelven a cargar datos de prueba. Nunca dirigirlas a la base funcional.

### Preparar la base independiente de inventario

El esquema de ventas de prueba selecciona explícitamente `superpollo_test`. Para crear la segunda base, generar una copia temporal que cambie únicamente ese nombre. Desde PowerShell, en la raíz del proyecto:

```powershell
New-Item -ItemType Directory -Path target -Force | Out-Null
(Get-Content src\test\resources\schema_mariadb_test.sql -Raw -Encoding UTF8) -replace '\bsuperpollo_test\b', 'superpollo_test_3fn' | Set-Content target\schema_inventario_test.sql -Encoding UTF8
```

El archivo generado es temporal y no se debe agregar a Git. Abrir MariaDB como administrador desde la raíz del proyecto y ejecutar:

```sql
SOURCE target/schema_inventario_test.sql;
USE superpollo_test_3fn;
SHOW TABLES;
```

En esa base vacía, ejecutar una sola vez:

```sql
SOURCE src/test/resources/datos_prueba_mariadb.sql;
```

El archivo de datos no selecciona ninguna base por sí mismo. Confirmar previamente con `SELECT DATABASE();` que se está usando `superpollo_test_3fn`. No ejecutar la ampliación del catálogo ni el trigger de rollback en esta base.

Crear el usuario de pruebas si todavía no existe:

```sql
CREATE USER 'superpollo_test_app'@'localhost'
IDENTIFIED BY 'TU_CONTRASENA_DE_PRUEBAS';
GRANT SELECT, INSERT, UPDATE, DELETE
ON superpollo_test_3fn.* TO 'superpollo_test_app'@'localhost';
```

Verificar que existen las cuatro categorías, los cuatro productos y sus existencias iniciales, además de los usuarios activos de prueba. Las pruebas consultan, entre otros registros, la categoría y el producto con ID 1. No repetir la carga de datos sobre una base ya poblada. La preparación es compatible con la estructura y los datos revisados; la ejecución desde una instalación nueva aún debe comprobarse.

Con ambas bases previamente preparadas, configurar las credenciales de conexión de MariaDB como se indicó antes y añadir:

```powershell
$env:SUPERPOLLO_TEST_DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Contrasena de pruebas de inventario" -AsSecureString)).Password
```

Ejecutar desde esa misma terminal:

```powershell
mvn clean test "-Dsuperpollo.integration=true"
```

### Resultado verificado el 10 de diciembre de 2026

| Clase | Pruebas aprobadas |
|---|---:|
| DetalleReservaTest | 8 |
| InventarioRepositoryTest | 1 |
| ProductoInventarioRepositoryTest | 1 |
| ProductoRepositoryTest | 1 |
| VentaIntegracionTest | 18 |
| VentaServiceTest | 6 |
| VentaTest | 8 |
| Total | 43 |

```text
Tests run: 43, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

La advertencia `Fallo controlado de prueba` durante la prueba de rollback es esperada si el resultado final no contiene errores.

También se realizaron pruebas manuales del login, los módulos administrativos, las tres cajas, reservas, cancelaciones, cobros, tickets, actualización de precios, baja lógica, venta de combos y registro de entradas y salidas con el usuario autenticado. Estas comprobaciones no sustituyen una auditoría completa de seguridad ni una instalación de prueba en otra computadora.

## Documentación por módulo

- [Ventas y cobros](README-ventas-cobros.md)
- [Productos e inventario](README-productos-inventario.md)
- [Usuarios y combos](README-usuarios-combos.md)

Estos documentos conservan el trabajo de cada integrante y describen sus módulos. Para instalación, configuración, usuarios y arranque del sistema integrado, seguir el presente README.

## Consideraciones de mantenimiento

- No incluir contraseñas, archivos de configuración con secretos, bases locales ni la carpeta `target/` en Git.
- Realizar respaldos antes de modificar datos o aplicar migraciones.
- Conservar los registros históricos de ventas y movimientos mediante bajas lógicas.
- Ejecutar las pruebas antes de fusionar cambios en la rama principal.

## Estado de integración

Los tres módulos se encuentran integrados y las 43 pruebas automatizadas fueron aprobadas. Se comprobó el arranque mediante el script y se realizaron pruebas funcionales con tres cajas conectadas a la base compartida. La documentación de instalación se actualizó con los scripts revisados. Queda pendiente verificar una instalación limpia en otra computadora y publicar la integración definitiva en `main`.
