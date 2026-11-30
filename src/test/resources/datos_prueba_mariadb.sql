-- Inicio de la transaccion
START TRANSACTION;

-- Roles
INSERT INTO roles (id_rol, nombre_rol, descripcion)
VALUES
    (1, 'ADMINISTRADOR', 'Administrador del sistema'),
    (2, 'CAJERO', 'Encargado de las ventas');

-- Usuarios de prueba
INSERT INTO usuarios
    (id_usuario, id_rol, nombre_completo,
     nombre_usuario, contrasena_hash)
VALUES
    (1, 2, 'Cajero de prueba 1', 'cajero1', 'HASH_PRUEBA'),
    (2, 2, 'Cajero de prueba 2', 'cajero2', 'HASH_PRUEBA'),
    (3, 2, 'Cajero de prueba 3', 'cajero3', 'HASH_PRUEBA');

-- Cajas
INSERT INTO cajas (id_caja, nombre)
VALUES
    (1, 'Caja 1'),
    (2, 'Caja 2'),
    (3, 'Caja 3');

-- Categorias
INSERT INTO categorias (id_categoria, nombre)
VALUES
    (1, 'Pollo'),
    (2, 'Helados'),
    (3, 'Botanas'),
    (4, 'Bebidas');

-- Productos
INSERT INTO productos
    (id_producto, id_categoria, codigo_barras,
     nombre, precio_unitario)
VALUES
    (1, 1, '1001', 'Pollo frito', 85.00),
    (2, 2, '1002', 'Helado', 25.00),
    (3, 3, '1003', 'Papas', 30.00),
    (4, 4, '1004', 'Refresco', 20.00);

-- Inventario
INSERT INTO inventario
    (id_producto, stock_actual, stock_minimo)
VALUES
    (1, 50, 5),
    (2, 40, 5),
    (3, 30, 5),
    (4, 3, 2);

-- Combos
INSERT INTO combos
    (id_combo, nombre, descripcion, precio_combo)
VALUES
    (1, 'Combo individual', 'Pollo y refresco', 90.00),
    (2, 'Combo familiar', 'Dos pollos, dos papas y dos helados', 250.00);

-- Componentes del combo individual
INSERT INTO combo_detalle
    (id_combo, id_producto, cantidad)
VALUES
    (1, 1, 1),
    (1, 4, 1);

-- Componentes del combo familiar
INSERT INTO combo_detalle
    (id_combo, id_producto, cantidad)
VALUES
    (2, 1, 2),
    (2, 2, 2),
    (2, 3, 2);

-- Movimientos iniciales de inventario
INSERT INTO movimientos_inventario
    (id_producto, id_usuario, tipo_movimiento,
     cantidad, observaciones)
VALUES
    (1, 1, 'ENTRADA', 50, 'Inventario inicial'),
    (2, 1, 'ENTRADA', 40, 'Inventario inicial'),
    (3, 1, 'ENTRADA', 30, 'Inventario inicial'),
    (4, 1, 'ENTRADA', 3, 'Inventario inicial');

-- Confirmar los registros
COMMIT;