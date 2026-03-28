package com.financemanager.repository;

import java.math.BigDecimal;

public class CategoriaGasto {
    public String categoria;
    public BigDecimal totalGastado;
    public BigDecimal porcentaje;
    
    public CategoriaGasto(String categoria, BigDecimal totalGastado, BigDecimal porcentaje) {
        this.categoria = categoria;
        this.totalGastado = totalGastado;
        this.porcentaje = porcentaje;
    }
}