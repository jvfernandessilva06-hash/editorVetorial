package org.example.Views;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.example.Controller.EditorContext;
import org.example.Controller.FerramentaDesenhar;
import org.example.Models.FormaGeometrica;
import org.example.Models.Ponto;
import org.example.Service.PersistenciaService;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class ContainerApp extends Application implements EditorContext.Listener {
    private EditorContext ctx;
    private Canvas canvas;
    private BarraLateralView barraLateral;
    private PainelStatusView painelStatus;
    private Stage stage;
    private boolean alteracoesNaoSalvas = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.ctx = new EditorContext();
        ctx.addListener(this);

        primaryStage.setTitle("Editor de Desenho Vetorial Interativo - JavaFX");

        BorderPane root = new BorderPane();

        Pane canvasPane = new Pane();
        canvas = new Canvas(800, 600);
        canvasPane.getChildren().add(canvas);
        
        canvas.widthProperty().bind(canvasPane.widthProperty());
        canvas.heightProperty().bind(canvasPane.heightProperty());

        canvas.widthProperty().addListener(obs -> onRedrawRequired());
        canvas.heightProperty().addListener(obs -> onRedrawRequired());

        root.setCenter(canvasPane);

        barraLateral = new BarraLateralView(ctx, this);
        root.setLeft(barraLateral);

        painelStatus = new PainelStatusView(ctx);
        root.setBottom(painelStatus);

        canvas.setOnMousePressed(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                ctx.getFerramentaAtual().aoPressionarMouse(event, ctx);
            }
        });

        canvas.setOnMouseDragged(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                ctx.getFerramentaAtual().aoArrastarMouse(event, ctx);
                painelStatus.atualizarCoordenadas(event.getX(), event.getY());
            }
        });

        canvas.setOnMouseReleased(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                ctx.getFerramentaAtual().aoSoltarMouse(event, ctx);
            }
        });

        canvas.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                ctx.getFerramentaAtual().aoClicar(event, ctx);
            }
        });

        canvas.setOnMouseMoved(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent event) {
                painelStatus.atualizarCoordenadas(event.getX(), event.getY());
            }
        });

        Scene scene = new Scene(root, 1024, 768);
        primaryStage.setScene(scene);

        primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
                if (alteracoesNaoSalvas) {
                    Alert alert = new Alert(AlertType.CONFIRMATION);
                    alert.setTitle("Alterações não salvas");
                    alert.setHeaderText("Você possui alterações que não foram salvas.");
                    alert.setContentText("Deseja fechar o editor e descartar as alterações?");

                    Optional<ButtonType> result = alert.showAndWait();
                    if (result.isPresent() && result.get() == ButtonType.OK) {
                    } else {
                        event.consume();
                    }
                }
            }
        });

        primaryStage.show();
        onRedrawRequired();
        requestStateUpdated();
    }

    @Override
    public void onRedrawRequired() {
        if (canvas == null) return;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (ctx.isGridWrappingHabilitado()) {
            gc.setStroke(Color.web("#e0e0e0"));
            gc.setLineWidth(0.5);
            double size = ctx.getGridSize();
            for (double x = 0; x < canvas.getWidth(); x += size) {
                gc.strokeLine(x, 0, x, canvas.getHeight());
            }
            for (double y = 0; y < canvas.getHeight(); y += size) {
                gc.strokeLine(0, y, canvas.getWidth(), y);
            }
        }

        List<FormaGeometrica> formas = ctx.getFormas();
        for (FormaGeometrica f : formas) {
            boolean sel = ctx.getFormasSelecionadas().contains(f);
            desenharFormas(gc, f, sel);
        }

        if (ctx.isDesenhandoSelecaoCaixa()) {
            gc.save();
            gc.setStroke(Color.web("#4285f4"));
            gc.setLineWidth(1.0);
            gc.setLineDashes(4.0, 4.0);
            
            double x1 = ctx.getSelX1();
            double y1 = ctx.getSelY1();
            double x2 = ctx.getSelX2();
            double y2 = ctx.getSelY2();
            
            double rx = Math.min(x1, x2);
            double ry = Math.min(y1, y2);
            double rw = Math.abs(x1 - x2);
            double rh = Math.abs(y1 - y2);
            
            gc.strokeRect(rx, ry, rw, rh);
            gc.restore();
        }
    }

    private void desenharFormas(GraphicsContext gc, FormaGeometrica f, boolean selecionada) {
        if (f instanceof org.example.Models.GrupoFormas) {
            org.example.Models.GrupoFormas g = (org.example.Models.GrupoFormas) f;
            for (FormaGeometrica filho : g.getFormas()) {
                desenharFormas(gc, filho, selecionada);
            }
            if (selecionada) {
                desenharDestaqueSelecao(gc, f);
            }
            return;
        }

        gc.setLineWidth(f.getEspessuraBorda());
        gc.setStroke(Color.web(f.getCorBordaHex()));
        gc.setFill(Color.web(f.getCorPreenchimentoHex()));

        if (f instanceof org.example.Models.Circulo) {
            org.example.Models.Circulo c = (org.example.Models.Circulo) f;
            Ponto cp = c.getCentroide();
            double r = c.getRaio();
            gc.fillOval(cp.getX() - r, cp.getY() - r, r * 2, r * 2);
            gc.strokeOval(cp.getX() - r, cp.getY() - r, r * 2, r * 2);
        } else {
            int n = f.getQuantidadePontos();
            if (n > 0) {
                double[] xPoints = new double[n];
                double[] yPoints = new double[n];
                for (int i = 0; i < n; i++) {
                    xPoints[i] = f.getPontos().get(i).getX();
                    yPoints[i] = f.getPontos().get(i).getY();
                }
                gc.fillPolygon(xPoints, yPoints, n);
                gc.strokePolygon(xPoints, yPoints, n);
                
                if (n < 3 && ctx.getFerramentaAtual() instanceof FerramentaDesenhar) {
                    for (int i = 0; i < n - 1; i++) {
                        gc.strokeLine(xPoints[i], yPoints[i], xPoints[i+1], yPoints[i+1]);
                    }
                }
            }
        }

        if (selecionada) {
            desenharDestaqueSelecao(gc, f);
        }
    }

    private void desenharDestaqueSelecao(GraphicsContext gc, FormaGeometrica f) {
        gc.save();
        gc.setStroke(Color.BLUE);
        gc.setLineWidth(1.0);
        gc.setLineDashes(4.0, 4.0);

        if (f instanceof org.example.Models.Circulo) {
            org.example.Models.Circulo c = (org.example.Models.Circulo) f;
            Ponto cp = c.getCentroide();
            double r = c.getRaio();
            gc.strokeOval(cp.getX() - r - 2, cp.getY() - r - 2, (r + 2) * 2, (r + 2) * 2);
            
            gc.setFill(Color.BLUE);
            gc.fillOval(cp.getX() - 4, cp.getY() - 4, 8, 8);
        } else if (f instanceof org.example.Models.GrupoFormas) {
            List<Ponto> pts = f.getPontos();
            if (!pts.isEmpty()) {
                double minX = Double.MAX_VALUE;
                double minY = Double.MAX_VALUE;
                double maxX = -Double.MAX_VALUE;
                double maxY = -Double.MAX_VALUE;
                for (Ponto p : pts) {
                    if (p.getX() < minX) minX = p.getX();
                    if (p.getY() < minY) minY = p.getY();
                    if (p.getX() > maxX) maxX = p.getX();
                    if (p.getY() > maxY) maxY = p.getY();
                }
                gc.strokeRect(minX - 4, minY - 4, (maxX - minX) + 8, (maxY - minY) + 8);
            }
        } else {
            int n = f.getQuantidadePontos();
            double[] xPoints = new double[n];
            double[] yPoints = new double[n];
            for (int i = 0; i < n; i++) {
                xPoints[i] = f.getPontos().get(i).getX();
                yPoints[i] = f.getPontos().get(i).getY();
            }
            if (n >= 3) {
                gc.strokePolygon(xPoints, yPoints, n);
            }
            
            gc.restore();
            gc.save();
            gc.setFill(Color.BLUE);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.0);
            for (Ponto p : f.getPontos()) {
                gc.fillRect(p.getX() - 4, p.getY() - 4, 8, 8);
                gc.strokeRect(p.getX() - 4, p.getY() - 4, 8, 8);
            }
        }
        gc.restore();
    }

    @Override
    public void onStateUpdated() {
        requestStateUpdated();
    }

    private void requestStateUpdated() {
        if (painelStatus != null) {
            painelStatus.atualizarStatus();
        }
        alteracoesNaoSalvas = true;
    }

    public void salvarArquivo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Desenho Vetorial");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Desenho (*.vdr)", "*.vdr"),
            new FileChooser.ExtensionFilter("Todos os Arquivos", "*.*")
        );
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                PersistenciaService.salvar(file, ctx.getFormas(), ctx.isGridWrappingHabilitado(), ctx.getGridSize());
                alteracoesNaoSalvas = false;
                
                Alert alert = new Alert(AlertType.INFORMATION);
                alert.setTitle("Salvar Sucesso");
                alert.setHeaderText(null);
                alert.setContentText("Desenho salvo com sucesso em:\n" + file.getAbsolutePath());
                alert.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erro de Persistência");
                alert.setHeaderText("Erro ao salvar o arquivo");
                alert.setContentText("Ocorreu uma falha ao tentar salvar o arquivo:\n" + ex.getMessage());
                alert.showAndWait();
            }
        }
    }

    public void carregarArquivo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Carregar Desenho Vetorial");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Desenho (*.vdr)", "*.vdr"),
            new FileChooser.ExtensionFilter("Todos os Arquivos", "*.*")
        );
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                PersistenciaService.DadosSalvos dados = PersistenciaService.carregar(file);
                ctx.setFormas(dados.getFormas());
                ctx.setGridWrappingHabilitado(dados.isGridHabilitado());
                ctx.setGridSize(dados.getGridSize());
                alteracoesNaoSalvas = false;
                
                onRedrawRequired();
                
                Alert alert = new Alert(AlertType.INFORMATION);
                alert.setTitle("Carregar Sucesso");
                alert.setHeaderText(null);
                alert.setContentText("Desenho carregado com sucesso!");
                alert.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert alert = new Alert(AlertType.ERROR);
                alert.setTitle("Erro de Persistência");
                alert.setHeaderText("Arquivo Corrompido");
                alert.setContentText("Não foi possível ler o arquivo. Ele pode estar corrompido ou em formato inválido:\n" + ex.getMessage());
                alert.showAndWait();
            }
        }
    }
}
