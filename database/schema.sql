SET search_path TO public;

-- 1. Usuarios
CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Categorías
CREATE TABLE categorias (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    tipo VARCHAR(20) CHECK (tipo IN ('ingreso', 'gasto')),
    padre_id INTEGER REFERENCES categorias(id) ON DELETE SET NULL
);

-- 3. Transacciones
CREATE TABLE transacciones (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    categoria_id INTEGER NOT NULL REFERENCES categorias(id) ON DELETE RESTRICT,
    monto DECIMAL(12,2) NOT NULL CHECK (monto > 0),
    descripcion TEXT,
    fecha DATE NOT NULL,
    tipo VARCHAR(20) CHECK (tipo IN ('diario', 'mensual', 'anual')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Presupuestos
CREATE TABLE presupuestos (
    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    categoria_id INTEGER NOT NULL REFERENCES categorias(id) ON DELETE CASCADE,
    monto_limite DECIMAL(12,2) NOT NULL CHECK (monto_limite > 0),
    periodo VARCHAR(20) CHECK (periodo IN ('mensual', 'anual')),
    anno INTEGER,
    mes INTEGER CHECK (mes BETWEEN 1 AND 12),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices
CREATE INDEX idx_transacciones_usuario ON transacciones(usuario_id);
CREATE INDEX idx_transacciones_fecha ON transacciones(fecha);
CREATE INDEX idx_transacciones_categoria ON transacciones(categoria_id);
CREATE INDEX idx_transacciones_tipo ON transacciones(tipo);
CREATE INDEX idx_presupuestos_usuario ON presupuestos(usuario_id);

-- Vista
CREATE OR REPLACE VIEW vista_resumen_mensual AS
SELECT 
    u.id as usuario_id,
    u.nombre,
    EXTRACT(YEAR FROM t.fecha) as anno,
    EXTRACT(MONTH FROM t.fecha) as mes,
    c.nombre as categoria,
    SUM(t.monto) as total_gastado
FROM transacciones t
JOIN usuarios u ON t.usuario_id = u.id
JOIN categorias c ON t.categoria_id = c.id
WHERE t.tipo = 'gasto'
GROUP BY u.id, u.nombre, EXTRACT(YEAR FROM t.fecha), 
         EXTRACT(MONTH FROM t.fecha), c.nombre;