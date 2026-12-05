USE superpollo;

START TRANSACTION;

-- Registrar los nuevos productos
INSERT INTO productos
(id_categoria, codigo_barras, nombre, descripcion, precio_unitario, activo)
VALUES
(1, '1005', 'Pollo crujiente', 'Pollo con cubierta crujiente', 90.00, 1),
(1, '1006', 'Pollo picante', 'Pollo con especias picantes', 95.00, 1),
(1, '1007', 'Pechuga de pollo', 'Pieza de pechuga', 65.00, 1),
(1, '1008', 'Pierna de pollo', 'Pieza de pierna', 35.00, 1),
(1, '1009', 'Muslo de pollo', 'Pieza de muslo', 40.00, 1),
(1, '1010', 'Alitas BBQ', 'Alitas con salsa BBQ', 85.00, 1),
(1, '1011', 'Alitas bufalo', 'Alitas con salsa picante', 85.00, 1),
(1, '1012', 'Nuggets de pollo', 'Porcion de nuggets', 60.00, 1),
(1, '1013', 'Tiras de pollo', 'Tiras de pollo empanizadas', 75.00, 1),

(2, '1014', 'Helado de vainilla', 'Helado sabor vainilla', 25.00, 1),
(2, '1015', 'Helado de chocolate', 'Helado sabor chocolate', 25.00, 1),
(2, '1016', 'Helado de fresa', 'Helado sabor fresa', 25.00, 1),
(2, '1017', 'Helado de limon', 'Helado sabor limon', 25.00, 1),
(2, '1018', 'Helado napolitano', 'Helado de tres sabores', 30.00, 1),

(3, '1019', 'Papas gajo', 'Porcion de papas gajo', 40.00, 1),
(3, '1020', 'Papas con queso', 'Papas con salsa de queso', 45.00, 1),
(3, '1021', 'Aros de cebolla', 'Aros de cebolla empanizados', 40.00, 1),
(3, '1022', 'Dedos de queso', 'Porcion de dedos de queso', 50.00, 1),
(3, '1023', 'Nachos', 'Nachos con queso', 45.00, 1),
(3, '1024', 'Palomitas de pollo', 'Trozos pequenos de pollo', 55.00, 1),

(4, '1025', 'Coca-Cola', 'Refresco de 600 ml', 25.00, 1),
(4, '1026', 'Sprite', 'Refresco de 600 ml', 25.00, 1),
(4, '1027', 'Fanta', 'Refresco de 600 ml', 25.00, 1),
(4, '1028', 'Agua natural', 'Botella de 600 ml', 15.00, 1),
(4, '1029', 'Agua de horchata', 'Vaso de 500 ml', 25.00, 1),
(4, '1030', 'Agua de jamaica', 'Vaso de 500 ml', 25.00, 1);

-- Asignar las existencias iniciales
INSERT INTO inventario
(id_producto, stock_actual, stock_minimo, fecha_actualizacion)
SELECT
    id_producto,
    CASE id_categoria
        WHEN 1 THEN 40
        WHEN 2 THEN 30
        WHEN 3 THEN 25
        WHEN 4 THEN 50
    END,
    5,
    NOW()
FROM productos
WHERE codigo_barras BETWEEN '1005' AND '1030';

-- Registrar los movimientos de entrada
INSERT INTO movimientos_inventario
(id_producto, id_usuario, id_venta, tipo_movimiento,
 cantidad, fecha_hora, observaciones)
SELECT
    p.id_producto,
    1,
    NULL,
    'ENTRADA',
    i.stock_actual,
    NOW(),
    'Carga inicial de nuevos productos'
FROM productos p
INNER JOIN inventario i
    ON p.id_producto = i.id_producto
WHERE p.codigo_barras BETWEEN '1005' AND '1030';

COMMIT;