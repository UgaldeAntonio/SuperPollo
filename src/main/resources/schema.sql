PRAGMA foreign_keys = ON;

-- Tabla de roles
CREATE TABLE IF NOT EXISTS roles (
    id_rol INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre_rol TEXT NOT NULL UNIQUE,
    descripcion TEXT
);

-- Tabla de categorias
CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE,
    descripcion TEXT,
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1))
);

-- Tabla de combos
CREATE TABLE IF NOT EXISTS combos (
    id_combo INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    descripcion TEXT,
    precio_combo INTEGER NOT NULL CHECK (precio_combo > 0),
    fecha_inicio TEXT,
    fecha_fin TEXT,
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1))
);
-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
    id_rol INTEGER NOT NULL,
    nombre_completo TEXT NOT NULL,
    nombre_usuario TEXT NOT NULL UNIQUE,
    contrasena_hash TEXT NOT NULL,
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1)),

    FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
);

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id_producto INTEGER PRIMARY KEY AUTOINCREMENT,
    id_categoria INTEGER NOT NULL,
    codigo_barras TEXT UNIQUE,
    nombre TEXT NOT NULL,
    descripcion TEXT,
    precio_unitario INTEGER NOT NULL
        CHECK (precio_unitario > 0),
    stock_actual INTEGER NOT NULL DEFAULT 0
        CHECK (stock_actual >= 0),
    stock_minimo INTEGER NOT NULL DEFAULT 0
        CHECK (stock_minimo >= 0),
    activo INTEGER NOT NULL DEFAULT 1
        CHECK (activo IN (0, 1)),

    FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria)
);

-- Tabla de detalles de combos
CREATE TABLE IF NOT EXISTS combo_detalle (
    id_combo_det INTEGER PRIMARY KEY AUTOINCREMENT,
    id_combo INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),

    FOREIGN KEY (id_combo) REFERENCES combos(id_combo),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto),

    UNIQUE (id_combo, id_producto)
);
-- Tabla de ventas
CREATE TABLE IF NOT EXISTS ventas (
    id_venta INTEGER PRIMARY KEY AUTOINCREMENT,
    folio_ticket TEXT NOT NULL UNIQUE,
    id_usuario INTEGER NOT NULL,
    fecha_hora TEXT NOT NULL,
    subtotal INTEGER NOT NULL CHECK (subtotal > 0),
    total INTEGER NOT NULL CHECK (total > 0),
    metodo_pago TEXT NOT NULL DEFAULT 'EFECTIVO',
    monto_recibido INTEGER NOT NULL,
    cambio INTEGER NOT NULL CHECK (cambio >= 0),
    estado TEXT NOT NULL DEFAULT 'COMPLETADA',

    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),

    CHECK (monto_recibido >= total),
    CHECK (cambio = monto_recibido - total)
);

-- Tabla de detalles de ventas
CREATE TABLE IF NOT EXISTS detalle_ventas (
    id_detalle INTEGER PRIMARY KEY AUTOINCREMENT,
    id_venta INTEGER NOT NULL,
    id_producto INTEGER,
    id_combo INTEGER,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario INTEGER NOT NULL CHECK (precio_unitario > 0),
    subtotal INTEGER NOT NULL CHECK (subtotal > 0),

    FOREIGN KEY (id_venta) REFERENCES ventas(id_venta),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    FOREIGN KEY (id_combo) REFERENCES combos(id_combo),

    CHECK (
        (id_producto IS NOT NULL AND id_combo IS NULL)
        OR
        (id_producto IS NULL AND id_combo IS NOT NULL)
    ),

    CHECK (subtotal = cantidad * precio_unitario)
);

-- Tabla de movimientos de inventario
CREATE TABLE IF NOT EXISTS movimientos_inventario (
    id_movimiento INTEGER PRIMARY KEY AUTOINCREMENT,
    id_producto INTEGER NOT NULL,
    id_usuario INTEGER NOT NULL,
    tipo_movimiento TEXT NOT NULL,
    cantidad INTEGER NOT NULL CHECK (cantidad > 0),
    stock_anterior INTEGER NOT NULL CHECK (stock_anterior >= 0),
    stock_nuevo INTEGER NOT NULL CHECK (stock_nuevo >= 0),
    fecha_hora TEXT NOT NULL,
    observaciones TEXT,

    FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);