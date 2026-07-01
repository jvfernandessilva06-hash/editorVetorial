package org.example.Views;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.example.Controller.*;

public class BarraLateralView extends ScrollPane {
    private EditorContext ctx;
    private ContainerApp app;

    public BarraLateralView(EditorContext ctx, ContainerApp app) {
        this.ctx = ctx;
        this.app = app;
        
        setFitToWidth(true);
        setPrefWidth(240); // Slightly wider for better button text display
        setMinWidth(220);
        
        // Style the ScrollPane itself to match the dark theme
        this.setStyle("-fx-background: #0f172a; " +
                      "-fx-background-color: #0f172a; " +
                      "-fx-viewport-background-color: #0f172a; " +
                      "-fx-border-color: #1e293b; " +
                      "-fx-border-width: 0 1 0 0; " +
                      "-fx-hbar-policy: never;"); // Hide horizontal scroll bar
        
        VBox vbox = new VBox(12); // Slightly larger spacing between elements
        vbox.setPadding(new Insets(15, 15, 40, 15)); // 40px padding at the bottom so nothing gets cut off!
        vbox.setStyle("-fx-background-color: #0f172a;"); // Sleek Slate 900 background
        
        // --- ESTILOS ---
        Label lblEstilos = new Label("--- ESTILOS ---");
        lblEstilos.setStyle("-fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-padding: 5 0 2 0;");
        
        Label lblPreenchimento = new Label("Cor Preenchimento:");
        lblPreenchimento.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
        ColorPicker cpPreenchimento = new ColorPicker(Color.web(ctx.getCorPreenchimentoAtual()));
        cpPreenchimento.setMaxWidth(Double.MAX_VALUE);
        cpPreenchimento.setStyle("-fx-background-color: #1e293b; -fx-color-label-visible: false; -fx-background-radius: 4; -fx-border-color: #334155; -fx-border-width: 1; -fx-border-radius: 4;");
        cpPreenchimento.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setCorPreenchimentoAtual(toHexString(cpPreenchimento.getValue()));
            }
        });

        Label lblBorda = new Label("Cor Borda:");
        lblBorda.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
        ColorPicker cpBorda = new ColorPicker(Color.web(ctx.getCorBordaAtual()));
        cpBorda.setMaxWidth(Double.MAX_VALUE);
        cpBorda.setStyle("-fx-background-color: #1e293b; -fx-color-label-visible: false; -fx-background-radius: 4; -fx-border-color: #334155; -fx-border-width: 1; -fx-border-radius: 4;");
        cpBorda.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setCorBordaAtual(toHexString(cpBorda.getValue()));
            }
        });

        Label lblEspessura = new Label("Espessura da Borda:");
        lblEspessura.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
        Slider sliderEspessura = new Slider(1, 10, ctx.getEspessuraBordaAtual());
        sliderEspessura.setShowTickMarks(true);
        sliderEspessura.setShowTickLabels(true);
        sliderEspessura.setMajorTickUnit(3);
        sliderEspessura.setMinorTickCount(1);
        sliderEspessura.setStyle("-fx-text-fill: #cbd5e1;");
        sliderEspessura.valueProperty().addListener(new ChangeListener<Number>() {
            @Override
            public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                ctx.setEspessuraBordaAtual(newValue.doubleValue());
            }
        });

        CheckBox cbGrid = new CheckBox("Grade Magnética (Snapping)");
        cbGrid.setSelected(ctx.isGridWrappingHabilitado());
        cbGrid.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 11px; -fx-padding: 5 0 5 0;");
        cbGrid.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setGridWrappingHabilitado(cbGrid.isSelected());
            }
        });

        // --- FERRAMENTAS ---
        Label lblFerramentas = new Label("--- FERRAMENTAS ---");
        lblFerramentas.setStyle("-fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-padding: 10 0 2 0;");

        ToggleGroup tgTools = new ToggleGroup();

        ToggleButton btnSelecionar = new ToggleButton("Selecionar");
        btnSelecionar.setToggleGroup(tgTools);
        btnSelecionar.setSelected(true);
        styleButton(btnSelecionar, false);
        btnSelecionar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setFerramentaAtual(new FerramentaSelecionar());
            }
        });

        ToggleButton btnLinhaLivre = new ToggleButton("Linha Livre / Desenhar");
        btnLinhaLivre.setToggleGroup(tgTools);
        styleButton(btnLinhaLivre, false);
        btnLinhaLivre.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setFerramentaAtual(new FerramentaDesenhar());
            }
        });

        ToggleButton btnEscalar = new ToggleButton("Escalar");
        btnEscalar.setToggleGroup(tgTools);
        styleButton(btnEscalar, false);
        btnEscalar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaTransformar tool = new FerramentaTransformar();
                tool.setModo(ModoFerramenta.ESCALA);
                ctx.setFerramentaAtual(tool);
            }
        });

        ToggleButton btnRotacionar = new ToggleButton("Rotacionar");
        btnRotacionar.setToggleGroup(tgTools);
        styleButton(btnRotacionar, false);
        btnRotacionar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaTransformar tool = new FerramentaTransformar();
                tool.setModo(ModoFerramenta.ROTACAO);
                ctx.setFerramentaAtual(tool);
            }
        });

        ToggleButton btnCisalhar = new ToggleButton("Cisalhar");
        btnCisalhar.setToggleGroup(tgTools);
        styleButton(btnCisalhar, false);
        btnCisalhar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaTransformar tool = new FerramentaTransformar();
                tool.setModo(ModoFerramenta.CISALHAMENTO);
                ctx.setFerramentaAtual(tool);
            }
        });

        ToggleButton btnEditarVertice = new ToggleButton("Editar Vértice");
        btnEditarVertice.setToggleGroup(tgTools);
        styleButton(btnEditarVertice, false);
        btnEditarVertice.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.setFerramentaAtual(new FerramentaEditarVertice());
            }
        });

        Button btnExcluir = new Button("Excluir Selecionados");
        styleButton(btnExcluir, true); // Style as danger button
        btnExcluir.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.excluirSelecionados();
            }
        });

        // --- FORMAS ---
        Label lblFormas = new Label("--- FORMAS ---");
        lblFormas.setStyle("-fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-padding: 10 0 2 0;");

        ToggleButton btnInserirQuadrado = new ToggleButton("Inserir Quadrado");
        btnInserirQuadrado.setToggleGroup(tgTools);
        styleButton(btnInserirQuadrado, false);
        btnInserirQuadrado.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaInserirForma tool = new FerramentaInserirForma();
                tool.setTipoForma("Quadrado");
                ctx.setFerramentaAtual(tool);
            }
        });

        ToggleButton btnInserirCirculo = new ToggleButton("Inserir Círculo");
        btnInserirCirculo.setToggleGroup(tgTools);
        styleButton(btnInserirCirculo, false);
        btnInserirCirculo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaInserirForma tool = new FerramentaInserirForma();
                tool.setTipoForma("Circulo");
                ctx.setFerramentaAtual(tool);
            }
        });

        ToggleButton btnInserirHexagono = new ToggleButton("Inserir Hexágono");
        btnInserirHexagono.setToggleGroup(tgTools);
        styleButton(btnInserirHexagono, false);
        btnInserirHexagono.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FerramentaInserirForma tool = new FerramentaInserirForma();
                tool.setTipoForma("Hexagono");
                ctx.setFerramentaAtual(tool);
            }
        });

        // --- CAMADAS/GRUPO ---
        Label lblGrupo = new Label("--- CAMADAS / GRUPO ---");
        lblGrupo.setStyle("-fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-padding: 10 0 2 0;");

        Button btnTrazerFrente = new Button("Trazer p/ Frente");
        styleButton(btnTrazerFrente, false);
        btnTrazerFrente.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.trazerParaFrente();
            }
        });

        Button btnEnviarTras = new Button("Enviar p/ Trás");
        styleButton(btnEnviarTras, false);
        btnEnviarTras.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.enviarParaTras();
            }
        });

        Button btnAgrupar = new Button("Agrupar");
        styleButton(btnAgrupar, false);
        btnAgrupar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.agruparSelecionados();
            }
        });

        Button btnDesagrupar = new Button("Desagrupar");
        styleButton(btnDesagrupar, false);
        btnDesagrupar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.desagruparSelecionados();
            }
        });

        // --- SISTEMA ---
        Label lblSistema = new Label("--- SISTEMA ---");
        lblSistema.setStyle("-fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-padding: 10 0 2 0;");

        Button btnDesfazer = new Button("Desfazer");
        styleButton(btnDesfazer, false);
        btnDesfazer.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.desfazer();
            }
        });

        Button btnRefazer = new Button("Refazer");
        styleButton(btnRefazer, false);
        btnRefazer.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ctx.refazer();
            }
        });

        Button btnSalvar = new Button("Salvar...");
        styleButton(btnSalvar, false);
        btnSalvar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                app.salvarArquivo();
            }
        });

        Button btnCarregar = new Button("Carregar...");
        styleButton(btnCarregar, false);
        btnCarregar.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                app.carregarArquivo();
            }
        });

        vbox.getChildren().addAll(
            lblEstilos, lblPreenchimento, cpPreenchimento, lblBorda, cpBorda, lblEspessura, sliderEspessura, cbGrid,
            lblFerramentas, btnSelecionar, btnLinhaLivre, btnEscalar, btnRotacionar, btnCisalhar, btnEditarVertice, btnExcluir,
            lblFormas, btnInserirQuadrado, btnInserirCirculo, btnInserirHexagono,
            lblGrupo, btnTrazerFrente, btnEnviarTras, btnAgrupar, btnDesagrupar,
            lblSistema, btnDesfazer, btnRefazer, btnSalvar, btnCarregar
        );
        
        setContent(vbox);
    }

    private void styleButton(ButtonBase btn, boolean isDanger) {
        String baseStyle = "-fx-background-color: #1e293b; -fx-text-fill: #cbd5e1; -fx-border-color: #334155; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-alignment: center;";
        String hoverStyle = "-fx-background-color: #334155; -fx-text-fill: #f8fafc; -fx-border-color: #475569; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-alignment: center;";
        String selectedStyle = "-fx-background-color: #0284c7; -fx-text-fill: #ffffff; -fx-border-color: #38bdf8; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-alignment: center;";
        
        if (isDanger) {
            baseStyle = "-fx-background-color: #7f1d1d; -fx-text-fill: #fecaca; -fx-border-color: #991b1b; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-alignment: center;";
            hoverStyle = "-fx-background-color: #991b1b; -fx-text-fill: #ffffff; -fx-border-color: #b91c1c; -fx-border-width: 1; -fx-border-radius: 4; -fx-background-radius: 4; -fx-font-size: 12px; -fx-padding: 6 12 6 12; -fx-alignment: center;";
        }
        
        final String fBase = baseStyle;
        final String fHover = hoverStyle;
        final String fSelected = selectedStyle;
        
        btn.setStyle(fBase);
        btn.setMaxWidth(Double.MAX_VALUE);
        
        btn.setOnMouseEntered(e -> {
            if (btn instanceof ToggleButton && ((ToggleButton) btn).isSelected()) {
                btn.setStyle(fSelected);
            } else {
                btn.setStyle(fHover);
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (btn instanceof ToggleButton && ((ToggleButton) btn).isSelected()) {
                btn.setStyle(fSelected);
            } else {
                btn.setStyle(fBase);
            }
        });
        
        if (btn instanceof ToggleButton) {
            ToggleButton tb = (ToggleButton) btn;
            tb.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    tb.setStyle(fSelected);
                } else {
                    tb.setStyle(fBase);
                }
            });
            if (tb.isSelected()) {
                tb.setStyle(fSelected);
            }
        }
    }

    private String toHexString(Color color) {
        int r = (int) Math.round(color.getRed() * 255);
        int g = (int) Math.round(color.getGreen() * 255);
        int b = (int) Math.round(color.getBlue() * 255);
        return String.format("#%02X%02X%02X", r, g, b);
    }
}
