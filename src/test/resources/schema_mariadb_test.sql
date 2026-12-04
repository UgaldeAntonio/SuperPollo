-- Creacion de la base de datos
CREATE DATABASE IF NOT EXISTS superpollo_test
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE superpollo_test;

-- Tabla de roles
CREATE TABLE IF NOT EXISTS roles (
    id_rol INT PRIMARY KEY AUTO_INCREMENT,
    nombre_rol VARCHAR(50) NOT NULL UNIQUE,
    descripcion TEXT
) ENGINE=InnoDB;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    id_rol INT NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    FOREIGN KEY (id_rol) REFERENCES roles(id_rol),

    CHECK (activo IN (0, 1))
) ENGINE=InnoDB;

-- Tabla de cajas
CREATE TABLE IF NOT EXISTS cajas (
    id_caja INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CHECK (activo IN (0, 1))
) ENGINE=InnoDB;

-- Tabla de categorias
CREATE TABLE IF NOT EXISTS categorias (
    id_categoria INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CHECK (activo IN (0, 1))
) ENGINE=InnoDB;

-- Tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id_producto INT PRIMARY KEY AUTO_INCREMENT,
    id_categoria INT NOT NULL,
    codigo_barras VARCHAR(50) UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio_unitario DECIMAL(10,2) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    FOREIGN KEY (id_categoria)
        REFERENCES categorias(id_categoria),

    CHECK (precio_unitario > 0),
    CHECK (activo IN (0, 1))
) ENGINE=InnoDB;

-- Tabla de inventario
CREATE TABLE IF NOT EXISTS inventario (
    id_producto INT PRIMARY KEY,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    fecha_actualizacion DATETIME NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    CHECK (stock_actual >= 0),
    CHECK (stock_minimo >= 0)
) ENGINE=InnoDB;

-- Tabla de combos
CREATE TABLE IF NOT EXISTS combos (
    id_combo INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio_combo DECIMAL(10,2) NOT NULL,
    fecha_inicio DATE,
    fecha_fin DATE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CHECK (precio_combo > 0),
    CHECK (activo IN (0, 1)),
    CHECK (
        fecha_inicio IS NULL
        OR fecha_fin IS NULL
        OR fecha_fin >= fecha_inicio
    )
) ENGINE=InnoDB;

-- Tabla de detalles de combos
CREATE TABLE IF NOT EXISTS combo_detalle (
    id_combo_det INT PRIMARY KEY AUTO_INCREMENT,
    id_combo INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,

    FOREIGN KEY (id_combo)
        REFERENCES combos(id_combo),

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    UNIQUE (id_combo, id_producto),

    CHECK (cantidad > 0)
) ENGINE=InnoDB;

-- Tabla de reservas
CREATE TABLE IF NOT EXISTS reservas (
    id_reserva INT PRIMARY KEY AUTO_INCREMENT,
    id_caja INT NOT NULL,
    id_usuario INT NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion DATETIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',

    FOREIGN KEY (id_caja)
        REFERENCES cajas(id_caja),

    FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    CHECK (estado IN (
        'ACTIVA',
        'COMPLETADA',
        'CANCELADA',
        'EXPIRADA'
    )),

    CHECK (fecha_expiracion > fecha_creacion),

    INDEX idx_reservas_estado_expiracion (estado, fecha_expiracion)
) ENGINE=InnoDB;

-- Tabla de detalles de reservas
CREATE TABLE IF NOT EXISTS detalle_reservas (
    id_detalle_reserva INT PRIMARY KEY AUTO_INCREMENT,
    id_reserva INT NOT NULL,
    id_producto INT,
    id_combo INT,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (id_reserva)
        REFERENCES reservas(id_reserva),

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    FOREIGN KEY (id_combo)
        REFERENCES combos(id_combo),

    CHECK (cantidad > 0),
    CHECK (precio_unitario > 0),

    CHECK (
        (id_producto IS NOT NULL AND id_combo IS NULL)
        OR
        (id_producto IS NULL AND id_combo IS NOT NULL)
    )
) ENGINE=InnoDB;

-- Tabla de productos reservados
CREATE TABLE IF NOT EXISTS reserva_productos (
    id_detalle_reserva INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,

    PRIMARY KEY (id_detalle_reserva, id_producto),

    FOREIGN KEY (id_detalle_reserva)
        REFERENCES detalle_reservas(id_detalle_reserva)
        ON DELETE CASCADE,

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    CHECK (cantidad > 0)
) ENGINE=InnoDB;

-- Tabla de ventas
CREATE TABLE IF NOT EXISTS ventas (
    id_venta INT PRIMARY KEY AUTO_INCREMENT,
    folio_ticket VARCHAR(50) NOT NULL UNIQUE,
    id_usuario INT NOT NULL,
    id_caja INT NOT NULL,
    id_reserva INT NOT NULL UNIQUE,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL DEFAULT 'EFECTIVO',
    monto_recibido DECIMAL(10,2) NOT NULL,
    cambio DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'COMPLETADA',

    FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    FOREIGN KEY (id_caja)
        REFERENCES cajas(id_caja),

    FOREIGN KEY (id_reserva)
        REFERENCES reservas(id_reserva),

    CHECK (subtotal > 0),
    CHECK (total > 0),
    CHECK (cambio >= 0),
    CHECK (monto_recibido >= total),
    CHECK (cambio = monto_recibido - total),
    CHECK (metodo_pago = 'EFECTIVO'),

    INDEX idx_ventas_fecha (fecha_hora)
) ENGINE=InnoDB;

-- Tabla de detalles de ventas
CREATE TABLE IF NOT EXISTS detalle_ventas (
    id_detalle INT PRIMARY KEY AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_producto INT,
    id_combo INT,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (id_venta)
        REFERENCES ventas(id_venta),

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    FOREIGN KEY (id_combo)
        REFERENCES combos(id_combo),

    CHECK (cantidad > 0),
    CHECK (precio_unitario > 0),
    CHECK (subtotal > 0),
    CHECK (subtotal = cantidad * precio_unitario),

    CHECK (
        (id_producto IS NOT NULL AND id_combo IS NULL)
        OR
        (id_producto IS NULL AND id_combo IS NOT NULL)
    )
) ENGINE=InnoDB;

-- Tabla de movimientos de inventario
CREATE TABLE IF NOT EXISTS movimientos_inventario (
    id_movimiento INT PRIMARY KEY AUTO_INCREMENT,
    id_producto INT NOT NULL,
    id_usuario INT NOT NULL,
    id_venta INT,
    tipo_movimiento VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones TEXT,

    FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto),

    FOREIGN KEY (id_usuario)
        REFERENCES usuarios(id_usuario),

    FOREIGN KEY (id_venta)
        REFERENCES ventas(id_venta),

    CHECK (cantidad > 0),
    CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA'))
) ENGINE=InnoDB;


