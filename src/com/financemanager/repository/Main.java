package src.com.financemanager.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

import src.com.financemanager.config.DatabaseConfig;
import src.com.financemanager.model.Transaccion;
import src.com.financemanager.repository.ReporteRepository;
import src.com.financemanager.repository.TransaccionRepository;

public class Main {
    public static void main(String[] args) {
        try {
         
            System.out.println("  FINANCE MANAGER - Etapa 1 y 2");
          
            
            TransaccionRepository repo = new TransaccionRepository();
            ReporteRepository repoReportes = new ReporteRepository();
            
            // Crear transacción
            System.out.println("Creando transacción...");
            Transaccion t = new Transaccion(
                1L, 3L, 
                new BigDecimal("150.00"),
                "Prueba desde Java",
                LocalDate.now(),
                "diario"
            );
            
            Transaccion creada = repo.crear(t);
            System.out.println(" Transacción creada con ID: " + creada.getId());
            
            // Gastos por mes
            System.out.println("\n Gastos por mes:");
            var resumen = repo.obtenerGastosPorMes(1L, 2026);
            for (var r : resumen) {
                System.out.println("  Mes " + r.mes + ": $" + r.total + 
                                 " (" + r.cantidad + " transacciones)");
            }
            
            // Gastos por categoría
            System.out.println("\n Gastos por categoría:");
            var categorias = repoReportes.obtenerGastosPorCategoriaConPorcentaje(2026);
            for (var c : categorias) {
                System.out.println("  " + c.categoria + ": $" + c.totalGastado + 
                                 " (" + c.porcentaje + "%)");
            }
            
            // Comparativa mensual
            System.out.println("\n Comparativa mensual:");
            var comparativa = repoReportes.obtenerComparativaMensual(2026);
            for (var c : comparativa) {
                String variacion = c.mesAnterior != null ? 
                    "$" + c.mesAnterior : "N/A";
                System.out.println("  Mes " + c.mes + ": $" + c.totalGastado + 
                                 " (Anterior: " + variacion + ")");
            }
            
            
            System.out.println(" Todos los tests completados");
           
            
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConfig.close();
        }
    }
}