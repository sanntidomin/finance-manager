package com.financemanager.repository;

import com.financemanager.config.DatabaseConfig;
import com.financemanager.model.Transaccion;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaccionRepository {
    
    public Transaccion crear(Transaccion transaccion) throws SQLException {
        String sql = "INSERT INTO transacciones (usuario_id, categoria_id, monto, descripcion, fecha, tipo) VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, transaccion.getUsuarioId());
            stmt.setLong(2, transaccion.getCategoriaId());
            stmt.setBigDecimal(3, transaccion.getMonto());
            stmt.setString(4, transaccion.getDescripcion());
            stmt.setDate(5, Date.valueOf(transaccion.getFecha()));
            stmt.setString(6, transaccion.getTipo());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                transaccion.setId(rs.getLong("id"));
            }
            return transaccion;
        }
    }
    
    public List<Transaccion> obtenerTodas() throws SQLException {
        String sql = "SELECT * FROM transacciones ORDER BY fecha DESC";
        List<Transaccion> transacciones = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Transaccion t = new Transaccion(
                    rs.getLong("usuario_id"),
                    rs.getLong("categoria_id"),
                    rs.getBigDecimal("monto"),
                    rs.getString("descripcion"),
                    rs.getDate("fecha").toLocalDate(),
                    rs.getString("tipo")
                );
                t.setId(rs.getLong("id"));
                transacciones.add(t);
            }
        }
        
        return transacciones;
    }
    
    public List<ResumenGastos> obtenerGastosPorMes(Long usuarioId, int anno) throws SQLException {
        String sql = """
            SELECT 
                EXTRACT(MONTH FROM fecha)::int as mes,
                SUM(monto) as total,
                COUNT(*) as cantidad
            FROM transacciones
            WHERE usuario_id = ? 
              AND EXTRACT(YEAR FROM fecha) = ?
              AND tipo = 'gasto'
            GROUP BY EXTRACT(MONTH FROM fecha)
            ORDER BY mes
            """;
        
        List<ResumenGastos> resultados = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, usuarioId);
            stmt.setInt(2, anno);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                resultados.add(new ResumenGastos(
                    rs.getInt("mes"),
                    rs.getBigDecimal("total"),
                    rs.getLong("cantidad")
                ));
            }
        }
        return resultados;
    }
}

class ResumenGastos {
    public int mes;
    public BigDecimal total;
    public long cantidad;
    
    public ResumenGastos(int mes, BigDecimal total, long cantidad) {
        this.mes = mes;
        this.total = total;
        this.cantidad = cantidad;
    }
}