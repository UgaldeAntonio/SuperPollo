-- Migracion de la estructura anterior

-- Seleccionar previamente la base de datos correspondiente
-- Realizar un respaldo antes de ejecutar este archivo
-- Verificar que los datos derivados sean consistentes
-- Ejecutar una sola vez y detenerse si ocurre un error

-- Eliminar el subtotal almacenado en los detalles
ALTER TABLE detalle_ventas
    DROP CONSTRAINT CONSTRAINT_3,
    DROP CONSTRAINT CONSTRAINT_4,
    DROP COLUMN subtotal;

-- Eliminar atributos redundantes de las ventas
ALTER TABLE ventas
    DROP CONSTRAINT CONSTRAINT_1,
    DROP CONSTRAINT CONSTRAINT_3,
    DROP CONSTRAINT CONSTRAINT_5,
    DROP CONSTRAINT CONSTRAINT_6,
    DROP COLUMN subtotal,
    DROP COLUMN cambio,
    DROP COLUMN metodo_pago,
    DROP COLUMN estado;