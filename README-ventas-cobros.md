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

Este archivo debe ejecutarse una sola vez despues de cargar
los datos originales de desarrollo. Se debe detener la ejecucion
y aplicar rollback si ocurre un error.

Se utilizo DBeaver para visualizar las tablas, consultar los
registros y generar el diagrama entidad-relacion.

Se comprobo el funcionamiento de los nuevos productos mediante
una venta, verificando el ticket, el cambio, el descuento de
existencias y los movimientos de salida.

La base de datos de pruebas automatizadas no fue modificada.
