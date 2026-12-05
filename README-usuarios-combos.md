# SuperPollo - Modulo de usuarios, combos e integracion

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

## Configuracion de MariaDB

Este modulo usa la misma base de datos del resto del proyecto.
Las instrucciones completas (instalacion, creacion de tablas,
usuario de la aplicacion y variables de entorno) estan en:

GUIA_MARIADB_Y_PRUEBAS.md

Resumen:

1. Ejecutar src/main/resources/schema_mariadb.sql.
2. Ejecutar src/test/resources/datos_prueba_mariadb.sql.
3. Crear el usuario superpollo_app con permisos SELECT, INSERT,
   UPDATE y DELETE sobre superpollo.
4. Definir las variables SUPERPOLLO_DB_USER y SUPERPOLLO_DB_PASSWORD.

## Usuarios iniciales

Al iniciar, el sistema crea (si no existen) los roles, las tres cajas
y estos usuarios:

| Usuario | Contrasena | Rol |
|---|---|---|
| admin | Admin123 | ADMINISTRADOR |
| cajero | Cajero123 | CAJERO |

Cambiar estas contrasenas antes de entregar el sistema.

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

Productos e Inventario: el menu busca las clases
com.superpollo.vista.VentanaProductos y
com.superpollo.vista.VentanaInventario (constructor sin parametros o
con int idUsuario, String nombre). Si no existen, avisa que el modulo
no esta integrado.

Para proteger cualquier ventana:

```java
Sesion.getInstancia().exigirPermiso(Permiso.CONSULTAR_REPORTES);
```

Para conocer al usuario con sesion abierta:

```java
Sesion.getInstancia().getUsuario();
```

## Pruebas

Se ejecutan en este orden (con MariaDB encendida y las variables
de entorno configuradas):

1. PruebaConexionMariaDB
2. PruebaInicializadorMariaDB
3. PruebaLogin
4. PruebaCombosMariaDB
5. PruebaVentanaLogin y Main (prueba visual)

## Como ejecutar

```
mvn compile exec:java "-Dexec.mainClass=com.superpollo.Main"
```

o con el boton Run de VS Code sobre Main.java usando un
.vscode/launch.json con las variables de entorno.
