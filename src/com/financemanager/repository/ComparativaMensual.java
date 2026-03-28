package com.financemanager.repository;

import java.math.BigDecimal;

public class ComparativaMensual {
    public int mes;
    public BigDecimal totalGastado;
    public BigDecimal mesAnterior;
    
    public ComparativaMensual(int mes, BigDecimal totalGastado, BigDecimal mesAnterior) {
        this.mes = mes;
        this.totalGastado = totalGastado;
        this.mesAnterior = mesAnterior;
    }
}