
-- 1. CTE: Gastos por Categoría con Porcentaje
WITH gastos_por_categoria AS (
    SELECT 
        c.nombre as categoria,
        SUM(t.monto) as total_gastado
    FROM transacciones t
    JOIN categorias c ON t.categoria_id = c.id
    WHERE t.tipo = 'gasto'
      AND EXTRACT(YEAR FROM t.fecha) = 2026
    GROUP BY c.nombre
),
total_gastos AS (
    SELECT SUM(total_gastado) as gran_total FROM gastos_por_categoria
)
SELECT 
    g.categoria,
    g.total_gastado,
    ROUND((g.total_gastado * 100.0 / t.gran_total), 2) as porcentaje,
    t.gran_total
FROM gastos_por_categoria g
CROSS JOIN total_gastos t
ORDER BY g.total_gastado DESC;


-- 2. Window Function: Comparativa Mes vs Mes Anterior

SELECT 
    mes,
    total_gastado,
    LAG(total_gastado) OVER (ORDER BY mes) as mes_anterior,
    total_gastado - LAG(total_gastado) OVER (ORDER BY mes) as variacion_absoluta,
    ROUND(
        ((total_gastado - LAG(total_gastado) OVER (ORDER BY mes)) * 100.0 / 
         LAG(total_gastado) OVER (ORDER BY mes)), 2
    ) as variacion_porcentual
FROM (
    SELECT 
        EXTRACT(MONTH FROM fecha) as mes,
        SUM(monto) as total_gastado
    FROM transacciones
    WHERE tipo = 'gasto'
    GROUP BY EXTRACT(MONTH FROM fecha)
) as gastos_mensuales
ORDER BY mes;


-- 3. Window Function: Ranking de Categorías por Gasto

SELECT 
    categoria,
    total_gastado,
    RANK() OVER (ORDER BY total_gastado DESC) as ranking,
    DENSE_RANK() OVER (ORDER BY total_gastado DESC) as dense_ranking,
    ROW_NUMBER() OVER (ORDER BY total_gastado DESC) as fila
FROM (
    SELECT 
        c.nombre as categoria,
        SUM(t.monto) as total_gastado
    FROM transacciones t
    JOIN categorias c ON t.categoria_id = c.id
    WHERE t.tipo = 'gasto'
    GROUP BY c.nombre
) as gastos_categoria
ORDER BY ranking;


-- 4. CTE + Window: Acumulado Anual de Gastos

WITH gastos_mensuales AS (
    SELECT 
        EXTRACT(MONTH FROM fecha) as mes,
        SUM(monto) as total_mensual
    FROM transacciones
    WHERE tipo = 'gasto'
      AND EXTRACT(YEAR FROM fecha) = 2026
    GROUP BY EXTRACT(MONTH FROM fecha)
)
SELECT 
    mes,
    total_mensual,
    SUM(total_mensual) OVER (ORDER BY mes) as acumulado_anual,
    ROUND(
        (SUM(total_mensual) OVER (ORDER BY mes) * 100.0 / 
         SUM(total_mensual) OVER ()), 2
    ) as porcentaje_acumulado
FROM gastos_mensuales
ORDER BY mes;


-- 5. Subquery: Usuarios que Excedieron Presupuesto
SELECT 
    u.nombre,
    p.categoria_id,
    c.nombre as categoria,
    p.monto_limite,
    COALESCE(g.gastado, 0) as gastado_real,
    COALESCE(g.gastado, 0) - p.monto_limite as excedente
FROM usuarios u
JOIN presupuestos p ON u.id = p.usuario_id
JOIN categorias c ON p.categoria_id = c.id
LEFT JOIN (
    SELECT 
        usuario_id,
        categoria_id,
        EXTRACT(MONTH FROM fecha) as mes,
        SUM(monto) as gastado
    FROM transacciones
    WHERE tipo = 'gasto'
    GROUP BY usuario_id, categoria_id, EXTRACT(MONTH FROM fecha)
) g ON u.id = g.usuario_id 
   AND p.categoria_id = g.categoria_id 
   AND p.mes = g.mes
WHERE COALESCE(g.gastado, 0) > p.monto_limite
ORDER BY excedente DESC;


-- 6. JOIN Múltiple: Reporte Completo de Transacciones

SELECT 
    t.id,
    u.nombre as usuario,
    c.nombre as categoria,
    cp.nombre as categoria_padre,
    t.monto,
    t.descripcion,
    t.fecha,
    t.tipo,
    CASE 
        WHEN t.tipo = 'gasto' THEN 'okay'
        WHEN t.tipo = 'ingreso' THEN 'not okay'
        ELSE 'maybe'
    END as icono
FROM transacciones t
JOIN usuarios u ON t.usuario_id = u.id
JOIN categorias c ON t.categoria_id = c.id
LEFT JOIN categorias cp ON c.padre_id = cp.id
ORDER BY t.fecha DESC, t.id;


-- 7. HAVING: 

SELECT 
    c.nombre as categoria,
    COUNT(*) as cantidad_transacciones,
    SUM(t.monto) as total_gastado,
    ROUND(AVG(t.monto), 2) as promedio_gasto,
    MIN(t.monto) as gasto_minimo,
    MAX(t.monto) as gasto_maximo
FROM transacciones t
JOIN categorias c ON t.categoria_id = c.id
WHERE t.tipo = 'gasto'
GROUP BY c.nombre
HAVING AVG(t.monto) > 100
ORDER BY promedio_gasto DESC;


-- 8. Window Function: Moving Average 

WITH gastos_mensuales AS (
    SELECT 
        EXTRACT(MONTH FROM fecha) as mes,
        SUM(monto) as total_mensual
    FROM transacciones
    WHERE tipo = 'gasto'
    GROUP BY EXTRACT(MONTH FROM fecha)
)
SELECT 
    mes,
    total_mensual,
    ROUND(
        AVG(total_mensual) OVER (
            ORDER BY mes 
            ROWS BETWEEN 2 PRECEDING AND CURRENT ROW
        ), 2
    ) as promedio_movil_3_meses
FROM gastos_mensuales
ORDER BY mes;


-- 9. CTE Jerárquico
WITH RECURSIVE arbol_categorias AS (
    -- Caso base: categorías sin padre
    SELECT 
        id,
        nombre,
        tipo,
        padre_id,
        0 as nivel,
        nombre as ruta
    FROM categorias
    WHERE padre_id IS NULL
    
    UNION ALL
    
    -- Caso recursivo: categorías con padre
    SELECT 
        c.id,
        c.nombre,
        c.tipo,
        c.padre_id,
        ac.nivel + 1,
        ac.ruta || ' > ' || c.nombre
    FROM categorias c
    JOIN arbol_categorias ac ON c.padre_id = ac.id
)
SELECT 
    REPEAT('  ', nivel) || nombre as categoria_arbol,
    nivel,
    ruta,
    tipo
FROM arbol_categorias
ORDER BY ruta;


-- 10. Vista Materializada
-- CREATE MATERIALIZED VIEW mv_resumen_diario AS
-- SELECT 
--     fecha,
--     usuario_id,
--     COUNT(*) as transacciones,
--     SUM(CASE WHEN tipo = 'gasto' THEN monto ELSE 0 END) as total_gastos,
--     SUM(CASE WHEN tipo = 'ingreso' THEN monto ELSE 0 END) as total_ingresos
-- FROM transacciones
-- GROUP BY fecha, usuario_id;

-- REFRESH MATERIALIZED VIEW mv_resumen_diario;