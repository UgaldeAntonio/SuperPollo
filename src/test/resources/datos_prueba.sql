-- Rol de prueba
INSERT OR IGNORE INTO roles
(id_rol, nombre_rol, descripcion)
VALUES (1, 'Empleado', 'Empleado de prueba');

-- Usuario de prueba
INSERT OR IGNORE INTO usuarios
(id_usuario, id_rol, nombre_completo, nombre_usuario,
contrasena_hash)
VALUES (1, 1, 'Usuario de prueba', 'cajero_prueba',
'NO_VALIDO_PARA_LOGIN');

-- Categorias
INSERT OR IGNORE INTO categorias
(id_categoria, nombre)
VALUES
(1, 'Pollo frito'),
(2, 'Helados'),
(3, 'Botanas');

-- Productos
INSERT OR IGNORE INTO productos
(id_producto, id_categoria, codigo_barras,
nombre, precio_unitario, stock_actual, stock_minimo)
VALUES
(1, 1, '1001', 'Pollo frito', 8500, 50, 5),
(2, 2, '1002', 'Helado', 2500, 40, 5),
(3, 3, '1003', 'Papas', 3000, 30, 5);

-- Combo
INSERT OR IGNORE INTO combos
(id_combo, nombre, descripcion, precio_combo)
VALUES
(1, 'Combo familiar', 'Pollo, helados y papas', 25000);

-- Productos que componen el combo
INSERT OR IGNORE INTO combo_detalle
(id_combo, id_producto, cantidad)
VALUES
(1, 1, 2),
(1, 2, 2),
(1, 3, 2);