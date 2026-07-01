package org.example.Views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import org.example.Controller.EditorContext;
import org.example.Models.FormaGeometrica;

public class PainelStatusView extends HBox {
    private Label lblCoordenadas;
    private Label lblTotalFormas;
    private Label lblDadosGeometricos;
    private EditorContext ctx;

    public PainelStatusView(EditorContext ctx) {
        this.ctx = ctx;
        setSpacing(20);
        setPadding(new Insets(5, 10, 5, 10));
        setStyle("-fx-background-color: #e0e0e0; -fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        lblCoordenadas = new Label("X: 0, Y: 0");
        lblTotalFormas = new Label("Formas: 0");
        lblDadosGeometricos = new Label("Área: 0.00 | Perímetro: 0.00");

        getChildren().addAll(lblCoordenadas, lblTotalFormas, lblDadosGeometricos);
    }

    public void atualizarCoordenadas(double x, double y) {
        lblCoordenadas.setText(String.format("X: %.0f, Y: %.0f", x, y));
    }

    public void atualizarStatus() {
        lblTotalFormas.setText("Formas: " + ctx.getFormas().size());
        
        double areaTotal = 0;
        double perimetroTotal = 0;
        for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
            areaTotal += f.calcularArea();
            perimetroTotal += f.calcularPerimetro();
        }
        
        lblDadosGeometricos.setText(String.format("Seleção - Área: %.2f | Perímetro: %.2f", areaTotal, perimetroTotal));
    }
}
