# SuperPollo - Modulo de usuarios, combos e integracion

> Sistema integrado: para instalar, configurar las bases de datos, iniciar sesión y ejecutar las pruebas completas, consultar el [README general](README.md). Las instrucciones de desarrollo independiente son históricas.

## Descripcion

Este modulo controla el acceso al sistema, los permisos de cada tipo
de usuario, el registro de combos y promociones, y el menu principal
que enlaza los demas modulos.

Esta pensado para trabajar con MariaDB y con tres cajas que comparten
la misma base de datos.

## Historias de usuario desarrolladas

- HU-01: Inicio de sesion.
- HU-09: Combos y promociones.
- Administracion de usuarios y roles (apoyo a HU-01).
- Menu principal e integracion de modulos.

## Tecnologias utilizadas

- Java 17 o superior.
- Maven.
- Java Swing.
- MariaDB 11.4.
- MariaDB Connector/J.
- Git y GitHub.

## Funcionalidades

- Inicio y cierre de sesion con usuario y contrasena.
- Validacion del tipo de usuario elegido contra el rol real de la BD.
- Mensajes claros cuando los datos son incorrectos.
- Bloqueo de 30 segundos tras 5 intentos fallidos del mismo usuario.
- Contrasenas almacenadas con hash PBKDF2 y sal aleatoria.
- Permisos por rol (Administrador y Cajero).
- Registro, edicion, activacion y desactivacion de combos.
- Vigencia opcional de combos (fecha de inicio y fin).
- Validacion de combos: nombre, precio mayor a cero, al menos un
  producto, cantidades validas y sin productos repetidos.
- Alta, edicion, cambio de contrasena y baja de usuarios.
- Proteccion para no dejar el sistema sin administrador activo.
- Menu principal que muestra solo los modulos permitidos.
- Eleccion de caja por computadora.

## Permisos por rol

| Modulo | Administrador | Cajero |
|---|---|---|
| Ventas | No | Si |
| Productos | Si | Solo consulta |
| Inventario | Si | No |
| Combos | Si | No |
| Reportes | Si | No |
| Usuarios | Si | No |

El modulo de ventas solo acepta usuarios con rol CAJERO, por lo que
el administrador no vende.

## Organizacion del codigo

- modelo: Usuario, Rol, Permiso, Combo, ComboDetalle, ProductoBasico.
- repositorio: UsuarioRepository, RolRepository, ComboRepository.
- servicio: AutenticacionService, UsuarioService, ComboService,
  SeguridadService, Sesion.
- vista: VentanaLogin, VentanaMenuPrincipal, VentanaCombos,
  DialogoCombo, DialogoProductos, PanelProductosCombo,
  VentanaUsuarios.
- configuracion: DatosIniciales, ConfiguracionCaja.
- Main: punto de entrada del sistema.

## Configuración de MariaDB

El módulo utiliza la base compartida `superpollo` y la conexión centralizada `ConexionMariaDB`. Consultar el README general para crear las tablas, configurar credenciales y preparar las bases de pruebas.

## Usuarios iniciales

En la primera ejecución se crean los roles, las tres cajas y el usuario `admin` si no existe. Su contraseña se obtiene de `SUPERPOLLO_ADMIN_PASSWORD` y debe tener al menos 12 caracteres. No se crean cajeros automáticamente; el administrador los registra desde Usuarios. La inicialización no reemplaza la contraseña de una cuenta existente.

## Eleccion de la caja

Cada computadora usa una caja, indicada con la propiedad
superpollo.caja (por defecto la 1):

-Dsuperpollo.caja=2

## Integracion con otros modulos

Ventas (se abre con el usuario y la caja de la sesion):

```java
new VentanaVentas(idUsuario, nombreUsuario, idCaja).setVisible(true);
```

Reportes:

```java
new VentanaReportes().setVisible(true);
```

Productos e inventario: el menú integrado permite administrar ambos módulos al administrador, mientras el cajero solo puede consultar productos. Los movimientos de inventario usan la sesión autenticada.

Para proteger cualquier ventana:

```java
Sesion.getInstancia().exigirPermiso(Permiso.CONSULTAR_REPORTES);
```

Para conocer al usuario con sesion abierta:

```java
Sesion.getInstancia().getUsuario();
```

## Pruebas

Las pruebas manuales del módulo incluyen login, permisos, gestión de usuarios y combos. Las clases auxiliares de desarrollo no sustituyen las pruebas del flujo integrado. El sistema completo registró 43 pruebas automatizadas aprobadas, además de las comprobaciones visuales de acceso y venta de combos. Consultar el README general para ejecutar Maven con las bases de pruebas independientes.

## Como ejecutar

```
mvn compile exec:java "-Dexec.mainClass=com.superpollo.Main"
```

o con el boton Run de VS Code sobre Main.java usando un
.vscode/launch.json con las variables de entorno.
