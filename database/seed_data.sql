

--1. Usuarios (2 registros)
INSERT INTO usuarios (nombre, email) VALUES
('Juan Pérez', 'juan@email.com'),
('María García', 'maria@email.com');

--2. Categorías (11 registros)
-- Ingresos
INSERT INTO categorias (nombre, tipo, padre_id) VALUES
('Salario', 'ingreso', NULL),
('Ventas', 'ingreso', NULL);

-- Gastos - Categorías principales
INSERT INTO categorias (nombre, tipo, padre_id) VALUES
('Alimentación', 'gasto', NULL),
('Transporte', 'gasto', NULL),
('Vivienda', 'gasto', NULL);

-- Subcategorías de Alimentación (padre_id = 3)
INSERT INTO categorias (nombre, tipo, padre_id) VALUES
('Supermercado', 'gasto', 3),
('Restaurantes', 'gasto', 3);

-- Subcategorías de Transporte (padre_id = 4)
INSERT INTO categorias (nombre, tipo, padre_id) VALUES
('Bus', 'gasto', 4),
('Taxi', 'gasto', 4);

-- Subcategorías de Vivienda (padre_id = 5)
INSERT INTO categorias (nombre, tipo, padre_id) VALUES
('Alquiler', 'gasto', 5),
('Servicios', 'gasto', 5);

--3. Transacciones (10 registros - para Juan, usuario_id = 1)
INSERT INTO transacciones (usuario_id, categoria_id, monto, descripcion, fecha, tipo) VALUES
-- Enero 2026
(1, 1, 3500.00, 'Salario Enero', '2026-01-05', 'mensual'),
(1, 3, 450.50, 'Supermercado Semana 1', '2026-01-08', 'diario'),
(1, 6, 120.00, 'Compras Supermercado', '2026-01-10', 'diario'),
(1, 7, 85.00, 'Cena restaurante', '2026-01-12', 'diario'),
(1, 4, 60.00, 'Pasajes bus', '2026-01-15', 'diario'),
(1, 10, 800.00, 'Alquiler Enero', '2026-01-01', 'mensual'),
(1, 11, 150.00, 'Luz y Agua', '2026-01-20', 'mensual'),
--Febrero 2026
(1, 1, 3500.00, 'Salario Febrero', '2026-02-05', 'mensual'),
(1, 3, 380.00, 'Supermercado Semana 1', '2026-02-07', 'diario'),
(1, 8, 45.00, 'Pasajes bus', '2026-02-10', 'diario');

--4. Presupuestos (3 registros - para Juan, usuario_id = 1)
INSERT INTO presupuestos (usuario_id, categoria_id, monto_limite, periodo, anno, mes) VALUES
(1, 3, 600.00, 'mensual', 2026, 1),
(1, 4, 150.00, 'mensual', 2026, 1),
(1, 5, 1000.00, 'mensual', 2026, 1);