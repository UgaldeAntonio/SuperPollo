# SuperPollo — Módulo de productos e inventario

> Sistema integrado: para instalar, configurar las bases de datos, iniciar sesión y ejecutar las pruebas completas, consultar el [README general](README.md). Las instrucciones de desarrollo independiente son históricas.

## Descripción

El módulo de productos e inventario forma parte del sistema SuperPollo y tiene como finalidad administrar el catálogo de productos, controlar las existencias de mercancía y mantener un historial de los movimientos realizados.

El desarrollo se realizó de manera independiente en la rama `productos-inventario`, respetando la estructura común de la base de datos y las responsabilidades de los demás integrantes del equipo.

## Tecnologías utilizadas

- Java 17.
- Java Swing.
- Apache Maven.
- MariaDB.
- JDBC.
- JUnit 5.
- Git y GitHub.
- Visual Studio Code.
- DBeaver.

## Funcionalidades

### Administración de productos

- Registro de productos.
- Actualización de información y precios.
- Desactivación mediante baja lógica.
- Consulta del catálogo.
- Búsqueda por nombre y código de barras.
- Visualización de categorías.
- Creación automática del registro de inventario.

### Control de inventario

- Consulta de existencias.
- Registro de entradas y salidas de mercancía.
- Configuración del stock mínimo.
- Identificación de productos con stock bajo.
- Validación de existencias insuficientes.
- Protección de mercancía reservada.
- Consulta del historial de movimientos.
- Identificación de productos activos e inactivos.
- Persistencia de información en MariaDB.

## Arquitectura del módulo

| Paquete | Responsabilidad |
|---|---|
| modelo | Representación de las entidades del sistema. |
| repositorio | Acceso y persistencia de datos mediante JDBC. |
| servicio | Lógica de negocio y validaciones. |
| vista | Interfaces gráficas mediante Java Swing. |
| configuracion | Configuración de la conexión con MariaDB. |

## Configuración de la base de datos

El módulo utiliza la estructura definitiva de SuperPollo en tercera forma normal (3FN), compuesta por 14 tablas.

Configuración local:

| Parámetro | Valor |
|---|---|
| Servidor | 127.0.0.1 |
| Puerto | 3307 |
| Base funcional | superpollo |
| Usuario | superpollo_app |
| Base de pruebas | superpollo_test_3fn |
| Usuario de pruebas | superpollo_test_app |

Las contraseñas se proporcionan mediante variables de entorno y no deben almacenarse en el repositorio.

## Ejecución de la aplicación

1. Tener instalado Java 17 y Apache Maven.
2. Iniciar el servidor MariaDB.
3. Importar la base de datos definitiva y configurar los permisos correspondientes.
4. Abrir una terminal PowerShell en la raíz del proyecto.
5. Ejecutar `.\iniciar-productos-inventario.ps1`.
6. Introducir la contraseña del usuario de MariaDB.

El script configura la conexión, compila el proyecto e inicia el login general. El administrador puede gestionar productos e inventario; el cajero solo consulta productos. Las entradas y salidas utilizan automáticamente el ID del usuario autenticado.

## Pruebas automatizadas

Para ejecutar las pruebas, es necesario configurar previamente la variable de entorno `SUPERPOLLO_TEST_DB_PASSWORD` con la contraseña del usuario de pruebas.

Comando de ejecución:

`mvn "-Dtest=ProductoRepositoryTest,InventarioRepositoryTest,ProductoInventarioRepositoryTest" test`

### Resultados obtenidos

| Clase de prueba | Resultado |
|---|---|
| ProductoRepositoryTest | Aprobada |
| InventarioRepositoryTest | Aprobada |
| ProductoInventarioRepositoryTest | Aprobada |

Resultado registrado el 10 de diciembre de 2026:

- Pruebas ejecutadas: 3.
- Fallos: 0.
- Errores: 0.
- Pruebas omitidas: 0.
- Resultado de Maven: BUILD SUCCESS.

Las pruebas automatizadas utilizan una base independiente para evitar modificaciones en los datos funcionales.

## Integración con otros módulos

El módulo utiliza la estructura común de MariaDB y contempla las reservas activas de mercancía para calcular las existencias disponibles.

Su desarrollo se mantiene separado de los módulos de ventas, cobros y administración de usuarios hasta que el equipo realice la integración correspondiente.

## Rama de desarrollo

`productos-inventario`

## Estado del proyecto

Módulo desarrollado con interfaces gráficas funcionales, persistencia en MariaDB, validaciones de inventario y pruebas automatizadas aprobadas. Integrado con los demás módulos del equipo. Las tres pruebas del módulo forman parte de las 43 pruebas aprobadas del sistema integrado.
