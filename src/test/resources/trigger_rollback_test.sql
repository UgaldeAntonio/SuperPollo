USE superpollo_test;

DELIMITER //

CREATE OR REPLACE TRIGGER prueba_fallo_movimiento
BEFORE INSERT ON movimientos_inventario
FOR EACH ROW
BEGIN
    IF NEW.tipo_movimiento = 'SALIDA'
        AND NEW.id_producto = 2
        AND NEW.cantidad = 3 THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fallo controlado de prueba';

    END IF;
END//

DELIMITER ;