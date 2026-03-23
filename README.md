# Finance Manager - Gestor de Finanzas Personales

[![Java](https://img.shields.io/badge/Java-17+-blue.svg)](https://openjdk.java.net/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-14+-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)



---

##  Descripción

**Finance Manager** es un sistema de gestión de finanzas personales que permite:
- Registrar ingresos y gastos diarios, mensuales y anuales
- Categorizar transacciones con jerarquías (categorías y subcategorías)
- Controlar presupuestos por categoría
- Generar reportes analíticos con SQL avanzado

---

##  Características

### Implementadas
- [x] CRUD completo de transacciones
- [x] Normalización 3FN en base de datos
- [x] Integridad referencial con Foreign Keys
- [x] Consultas analíticas con CTEs y Window Functions
- [x] Connection Pool (HikariCP)
- [x] Índices para optimización de consultas
- [x] Vistas analíticas predefinidas

### Próximas
- [ ] Interfaz gráfica (JavaFX o Web)
- [ ] Modelo dimensional (Star Schema)
- [ ] Exportación de reportes a CSV/Excel
- [ ] Autenticación de usuarios

---

##  Arquitectura

### Modelo de Datos (OLTP)

### Tecnologías

| Capa | Tecnología |
|------|------------|
| **Base de Datos** | PostgreSQL 14+ |
| **Backend** | Java 17+ |
| **Connection Pool** | HikariCP 5.1.0 |
| **JDBC Driver** | PostgreSQL 42.6.0 |

---

## Estructura del Proyecto
finance-manager/
├── database/
│ ├── schema.sql # Creación de tablas e índices
│ ├── seed_data.sql # Datos de prueba (26 registros)
│ └── queries_analiticas.sql # Consultas avanzadas (CTEs, Window Functions)
├── lib/
│ ├── postgresql-42.6.0.jar
│ └── HikariCP-5.1.0.jar
├── src/
│ └── com/financemanager/
│ ├── Main.java # Punto de entrada
│ ├── config/
│ │ └── DatabaseConfig.java # Configuración de conexión
│ ├── model/
│ │ └── Transaccion.java # Entidad principal
│ └── repository/
│ ├── TransaccionRepository.java # CRUD operations
│ └── ReporteRepository.java # Consultas analíticas
├── run.bat # Script de compilación/ejecución (Windows)
├── README.md
└── .gitignore

---



