package com.financemanager.ui;

import com.financemanager.config.DatabaseConfig;
import com.financemanager.model.Transaccion;
import com.financemanager.repository.TransaccionRepository;
import com.financemanager.repository.ReporteRepository;
import com.financemanager.repository.CategoriaGasto;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FinanceManagerUI extends Application {
    
    private TransaccionRepository repo;
    private ReporteRepository repoReportes;
    
    private VBox vboxTotalGastos;
    private VBox vboxTotalIngresos;
    private VBox vboxSaldo;
    private Label lblValorGastos;
    private Label lblValorIngresos;
    private Label lblValorSaldo;
    private TableView<TransaccionTabla> tablaTransacciones;
    private PieChart chartCategoria;
    private ObservableList<TransaccionTabla> datosTabla;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("🔵 Iniciando Finance Manager UI...");
            
            // Inicializar repositorios
            repo = new TransaccionRepository();
            repoReportes = new ReporteRepository();
            System.out.println("✅ Repositorios inicializados");
            
            primaryStage.setTitle("💰 Finance Manager v2.0");
            
            BorderPane root = new BorderPane();
            root.setTop(crearHeader());
            root.setLeft(crearSidebar());
            root.setCenter(crearContenidoPrincipal());
            
            Scene scene = new Scene(root, 1100, 700);
            primaryStage.setScene(scene);
            primaryStage.show();
            
            System.out.println("🟢 Ventana mostrada, cargando datos...");
            cargarDatos();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error crítico al iniciar: " + e.getMessage());
        }
    }
    
    private VBox crearHeader() {
        VBox header = new VBox(5);
        header.setStyle("-fx-background-color: linear-gradient(to right, #2c3e50, #3498db); -fx-padding: 15px;");
        header.setAlignment(Pos.CENTER);
        
        Label titulo = new Label("💰 Finance Manager");
        titulo.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label subtitulo = new Label("Gestor de Finanzas Personales - JavaFX + PostgreSQL");
        subtitulo.setStyle("-fx-font-size: 14px; -fx-text-fill: #ecf0f1;");
        
        header.getChildren().addAll(titulo, subtitulo);
        return header;
    }
    
    private VBox crearSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #34495e;");
        
        Label lblMenu = new Label("📋 Menú");
        lblMenu.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lblMenu.setStyle("-fx-text-fill: white;");
        
        Button btnInicio = crearBotonMenu("🏠 Inicio", e -> {
            System.out.println(" Botón Inicio presionado");
            cargarDatos();
        });
        
        Button btnRegistrar = crearBotonMenu("📝 Registrar", e -> {
            System.out.println("🔵 Botón Registrar presionado");
            registrarTransaccion();
        });
        
        Button btnRefrescar = crearBotonMenu("🔄 Refrescar", e -> {
            System.out.println("🔵 Botón Refrescar presionado");
            cargarDatos();
        });
        
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        
        Button btnSalir = crearBotonMenu("🚪 Salir", e -> {
            DatabaseConfig.close();
            System.exit(0);
        });
        btnSalir.setStyle("-fx-background-color: #e74c3c;");
        
        sidebar.getChildren().addAll(lblMenu, btnInicio, btnRegistrar, btnRefrescar, spacer, btnSalir);
        return sidebar;
    }
    
    private Button crearBotonMenu(String texto, javafx.event.EventHandler<javafx.scene.input.MouseEvent> action) {
        Button btn = new Button(texto);
        btn.setPrefWidth(190);
        btn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10px;");
        btn.setOnMouseClicked(action);
        return btn;
    }
    
    private VBox crearContenidoPrincipal() {
        VBox contenido = new VBox(15);
        contenido.setPadding(new Insets(20));
        contenido.setStyle("-fx-background-color: #ecf0f1;");
        
        HBox metricas = crearPanelMetricas();
        
        TabPane tabs = new TabPane();
        
        Tab tabTransacciones = new Tab("📋 Transacciones");
        tabTransacciones.setClosable(false);
        tabTransacciones.setContent(crearTablaTransacciones());
        
        Tab tabGraficos = new Tab("📊 Gráficos");
        tabGraficos.setClosable(false);
        tabGraficos.setContent(crearGraficos());
        
        tabs.getTabs().addAll(tabTransacciones, tabGraficos);
        
        contenido.getChildren().addAll(metricas, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        
        return contenido;
    }
    
    private HBox crearPanelMetricas() {
        HBox metricas = new HBox(20);
        metricas.setPadding(new Insets(10));
        metricas.setStyle("-fx-background-color: white; -fx-background-radius: 10px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        
        vboxTotalGastos = crearMetrica("🔴 Total Gastos", "$0.00", "#e74c3c");
        lblValorGastos = (Label) vboxTotalGastos.getChildren().get(1);
        
        vboxTotalIngresos = crearMetrica("🟢 Total Ingresos", "$0.00", "#27ae60");
        lblValorIngresos = (Label) vboxTotalIngresos.getChildren().get(1);
        
        vboxSaldo = crearMetrica("💵 Saldo", "$0.00", "#3498db");
        lblValorSaldo = (Label) vboxSaldo.getChildren().get(1);
        
        metricas.getChildren().addAll(vboxTotalGastos, vboxTotalIngresos, vboxSaldo);
        return metricas;
    }
    
    private VBox crearMetrica(String titulo, String valor, String color) {
        VBox metrica = new VBox(5);
        metrica.setAlignment(Pos.CENTER);
        metrica.setPadding(new Insets(20));
        metrica.setStyle("-fx-background-color: " + color + "22; -fx-background-radius: 8px; -fx-min-width: 250px;");
        
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        metrica.getChildren().addAll(lblTitulo, lblValor);
        return metrica;
    }
    
    private VBox crearTablaTransacciones() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 10px;");
        
        // Inicializar lista observable
        datosTabla = FXCollections.observableArrayList();
        
        tablaTransacciones = new TableView<>(datosTabla);
        tablaTransacciones.setStyle("-fx-font-size: 13px;");
        
        TableColumn<TransaccionTabla, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFecha.setPrefWidth(100);
        
        TableColumn<TransaccionTabla, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDescripcion.setPrefWidth(250);
        
        TableColumn<TransaccionTabla, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCategoria.setPrefWidth(150);
        
        TableColumn<TransaccionTabla, BigDecimal> colMonto = new TableColumn<>("Monto");
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        colMonto.setPrefWidth(120);
        
        TableColumn<TransaccionTabla, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTipo.setPrefWidth(100);
        
        tablaTransacciones.getColumns().addAll(colFecha, colDescripcion, colCategoria, colMonto, colTipo);
        
        panel.getChildren().add(tablaTransacciones);
        VBox.setVgrow(tablaTransacciones, Priority.ALWAYS);
        
        return panel;
    }
    
    private VBox crearGraficos() {
        VBox panel = new VBox(20);
        panel.setPadding(new Insets(10));
        
        try {
            Label lblTitulo = new Label("📊 Gastos por Categoría");
            lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            
            chartCategoria = new PieChart();
            chartCategoria.setLegendSide(javafx.geometry.Side.RIGHT);
            
            List<CategoriaGasto> categorias = repoReportes.obtenerGastosPorCategoriaConPorcentaje(2026);
            System.out.println("🟢 Categorías cargadas: " + categorias.size());
            
            for (CategoriaGasto c : categorias) {
                PieChart.Data data = new PieChart.Data(c.categoria + " ($" + c.totalGastado + ")", c.totalGastado.doubleValue());
                chartCategoria.getData().add(data);
            }
            
            panel.getChildren().addAll(lblTitulo, chartCategoria);
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar gráficos: " + e.getMessage());
            e.printStackTrace();
            panel.getChildren().add(new Label("Error al cargar gráficos: " + e.getMessage()));
        }
        
        return panel;
    }
    
    private void cargarDatos() {
        System.out.println("🔵 Cargando datos desde PostgreSQL...");
        
        try {
            // Cargar gastos desde BD
            List<CategoriaGasto> categorias = repoReportes.obtenerGastosPorCategoriaConPorcentaje(2026);
            BigDecimal totalGastos = BigDecimal.ZERO;
            
            for (CategoriaGasto c : categorias) {
                totalGastos = totalGastos.add(c.totalGastado);
            }
            
            System.out.println("🟢 Total gastos desde BD: $" + totalGastos);
            
            // Ingresos de ejemplo (hardcodeado por ahora)
            BigDecimal totalIngresos = new BigDecimal("7000.00");
            BigDecimal saldo = totalIngresos.subtract(totalGastos);
            
            // Actualizar métricas
            lblValorGastos.setText(String.format("$%.2f", totalGastos));
            lblValorIngresos.setText(String.format("$%.2f", totalIngresos));
            lblValorSaldo.setText(String.format("$%.2f", saldo));
            
            // Cargar transacciones en la tabla
            cargarTransaccionesDesdeBD();
            
            System.out.println("✅ Datos cargados exitosamente");
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar datos: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error al cargar datos: " + e.getMessage() + "\n\nVerificá:\n1. PostgreSQL está corriendo\n2. Contraseña es correcta en DatabaseConfig.java\n3. Base de datos finance_db existe");
        }
    }
    
    private void cargarTransaccionesDesdeBD() {
        System.out.println("🔵 Cargando transacciones desde BD...");
        
        try {
            // Intentar cargar desde BD
            List<Transaccion> transacciones = repo.obtenerTodas();
            System.out.println("🟢 Transacciones encontradas: " + transacciones.size());
            
            datosTabla.clear();
            for (Transaccion t : transacciones) {
                datosTabla.add(new TransaccionTabla(
                    t.getFecha().toString(),
                    t.getDescripcion(),
                    "Categoría " + t.getCategoriaId(),
                    t.getMonto(),
                    t.getTipo()
                ));
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar transacciones: " + e.getMessage());
            // Si falla, mostrar datos de ejemplo
            System.out.println("🟡 Mostrando datos de ejemplo...");
            cargarTransaccionesEjemplo();
        }
    }
    
    private void cargarTransaccionesEjemplo() {
        System.out.println("🟡 Cargando datos de ejemplo (sin BD)...");
        
        datosTabla.clear();
        
        datosTabla.add(new TransaccionTabla("2026-01-05", "Salario Enero", "Salario", new BigDecimal("3500.00"), "ingreso"));
        datosTabla.add(new TransaccionTabla("2026-01-08", "Supermercado Semana 1", "Alimentación", new BigDecimal("450.50"), "gasto"));
        datosTabla.add(new TransaccionTabla("2026-01-10", "Compras Supermercado", "Supermercado", new BigDecimal("120.00"), "gasto"));
        datosTabla.add(new TransaccionTabla("2026-01-12", "Cena restaurante", "Restaurantes", new BigDecimal("85.00"), "gasto"));
        datosTabla.add(new TransaccionTabla("2026-01-15", "Pasajes bus", "Transporte", new BigDecimal("60.00"), "gasto"));
        datosTabla.add(new TransaccionTabla("2026-01-01", "Alquiler Enero", "Vivienda", new BigDecimal("800.00"), "gasto"));
        datosTabla.add(new TransaccionTabla("2026-01-20", "Luz y Agua", "Servicios", new BigDecimal("150.00"), "gasto"));
        
        System.out.println("✅ " + datosTabla.size() + " transacciones de ejemplo cargadas");
    }
    
    private void registrarTransaccion() {
        System.out.println("🔵 Abriendo diálogo de registro...");
        
        Dialog<Transaccion> dialog = new Dialog<>();
        dialog.setTitle("Registrar Transacción");
        dialog.setHeaderText("📝 Nueva Transacción");
        
        ButtonType guardarButtonType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardarButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField txtMonto = new TextField();
        txtMonto.setPromptText("Ej: 150.00");
        TextField txtDescripcion = new TextField();
        txtDescripcion.setPromptText("Descripción");
        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("gasto", "ingreso");
        cbTipo.setValue("gasto");
        ComboBox<String> cbCategoria = new ComboBox<>();
        cbCategoria.getItems().addAll("Alimentación", "Transporte", "Vivienda", "Servicios", "Ocio", "Salario", "Otros");
        cbCategoria.setValue("Alimentación");
        
        grid.add(new Label("Monto:"), 0, 0);
        grid.add(txtMonto, 1, 0);
        grid.add(new Label("Descripción:"), 0, 1);
        grid.add(txtDescripcion, 1, 1);
        grid.add(new Label("Tipo:"), 0, 2);
        grid.add(cbTipo, 1, 2);
        grid.add(new Label("Categoría:"), 0, 3);
        grid.add(cbCategoria, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == guardarButtonType) {
                try {
                    BigDecimal monto = new BigDecimal(txtMonto.getText());
                    return new Transaccion(1L, 1L, monto, txtDescripcion.getText(), LocalDate.now(), cbTipo.getValue());
                } catch (Exception e) {
                    System.err.println("❌ Error al convertir monto: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(transaccion -> {
            System.out.println("🔵 Intentando guardar transacción...");
            try {
                Transaccion creada = repo.crear(transaccion);
                System.out.println("✅ Transacción creada con ID: " + creada.getId());
                mostrarMensaje("✅ Éxito", "Transacción creada correctamente");
                cargarDatos();
            } catch (Exception e) {
                System.err.println("❌ Error al guardar: " + e.getMessage());
                e.printStackTrace();
                mostrarError("Error al guardar: " + e.getMessage() + "\n\nVerificá la conexión a PostgreSQL");
            }
        });
    }
    
    private void mostrarMensaje(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("❌ Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

class TransaccionTabla {
    private String fecha;
    private String descripcion;
    private String categoria;
    private BigDecimal monto;
    private String tipo;
    
    public TransaccionTabla(String fecha, String descripcion, String categoria, BigDecimal monto, String tipo) {
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.monto = monto;
        this.tipo = tipo;
    }
    
    public String getFecha() { return fecha; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public BigDecimal getMonto() { return monto; }
    public String getTipo() { return tipo; }
}