package src.com.financemanager.repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import src.com.financemanager.config.DatabaseConfig;

public class ReporteRepository {
    
    public List<CategoriaGasto> obtenerGastosPorCategoriaConPorcentaje(int anno) throws SQLException {
        String sql = """
            WITH gastos_por_categoria AS (
                SELECT 
                    c.nombre as categoria,
                    SUM(t.monto) as total_gastado
                FROM transacciones t
                JOIN categorias c ON t.categoria_id = c.id
                WHERE t.tipo = 'gasto'
                  AND EXTRACT(YEAR FROM t.fecha) = ?
                GROUP BY c.nombre
            ),
            total_gastos AS (
                SELECT SUM(total_gastado) as gran_total FROM gastos_por_categoria
            )
            SELECT 
                g.categoria,
                g.total_gastado,
                ROUND((g.total_gastado * 100.0 / t.gran_total), 2) as porcentaje
            FROM gastos_por_categoria g
            CROSS JOIN total_gastos t
            ORDER BY g.total_gastado DESC
            """;
        
        List<CategoriaGasto> resultados = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, anno);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                resultados.add(new CategoriaGasto(
                    rs.getString("categoria"),
                    rs.getBigDecimal("total_gastado"),
                    rs.getBigDecimal("porcentaje")
                ));
            }
        }
        return resultados;
    }
    
    public List<ComparativaMensual> obtenerComparativaMensual(int anno) throws SQLException {
        String sql = """
            SELECT 
                mes,
                total_gastado,
                LAG(total_gastado) OVER (ORDER BY mes) as mes_anterior
            FROM (
                SELECT 
                    EXTRACT(MONTH FROM fecha)::int as mes,
                    SUM(monto) as total_gastado
                FROM transacciones
                WHERE tipo = 'gasto'
                  AND EXTRACT(YEAR FROM fecha) = ?
                GROUP BY EXTRACT(MONTH FROM fecha)
            ) as gastos_mensuales
            ORDER BY mes
            """;
        
        List<ComparativaMensual> resultados = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, anno);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                resultados.add(new ComparativaMensual(
                    rs.getInt("mes"),
                    rs.getBigDecimal("total_gastado"),
                    rs.getBigDecimal("mes_anterior")
                ));
            }
        }
        return resultados;
    }
}

class CategoriaGasto {
    public String categoria;
    public BigDecimal totalGastado;
    public BigDecimal porcentaje;
    
    public CategoriaGasto(String categoria, BigDecimal totalGastado, BigDecimal porcentaje) {
        this.categoria = categoria;
        this.totalGastado = totalGastado;
        this.porcentaje = porcentaje;
    }
}

class ComparativaMensual {
    public int mes;
    public BigDecimal totalGastado;
    public BigDecimal mesAnterior;
    
    public ComparativaMensual(int mes, BigDecimal totalGastado, BigDecimal mesAnterior) {
        this.mes = mes;
        this.totalGastado = totalGastado;
        this.mesAnterior = mesAnterior;
    }
}