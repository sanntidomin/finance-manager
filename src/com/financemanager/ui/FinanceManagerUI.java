package com.financemanager.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FinanceManagerUI extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("💰 Finance Manager v1.0");
            
            BorderPane root = new BorderPane();
            root.setPadding(new Insets(10));
            
            // Header
            VBox header = new VBox(10);
            header.setStyle("-fx-background-color: #2c3e50; -fx-padding: 15px;");
            header.setAlignment(Pos.CENTER);
            
            Label titulo = new Label("💰 Finance Manager");
            titulo.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");
            
            header.getChildren().add(titulo);
            root.setTop(header);
            
            // Centro
            Label lblCentro = new Label("🎨 Interfaz JavaFX Funcionando\n\n✅ Conexión a PostgreSQL lista\n📊 Reportes disponibles");
            lblCentro.setStyle("-fx-font-size: 18px; -fx-text-alignment: center;");
            lblCentro.setAlignment(Pos.CENTER);
            
            root.setCenter(lblCentro);
            
            // Footer
            Label footer = new Label("© 2026 Finance Manager - Arquitectura de Datos");
            footer.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
            footer.setPadding(new Insets(10));
            root.setBottom(footer);
            
            Scene scene = new Scene(root, 600, 400);
            primaryStage.setScene(scene);
            primaryStage.show();
            
            System.out.println("✅ JavaFX iniciado correctamente");
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}