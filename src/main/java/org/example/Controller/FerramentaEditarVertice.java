package org.example.Controller;

import javafx.scene.input.MouseEvent;
import org.example.Models.FormaGeometrica;
import org.example.Models.Ponto;

public class FerramentaEditarVertice implements Ferramenta {
    private Ponto verticeSelecionado = null;
    private boolean editando = false;

    @Override
    public void aoPressionarMouse(MouseEvent e, EditorContext ctx) {
        if (ctx.getFormasSelecionadas().isEmpty()) return;
        
        double px = e.getX();
        double py = e.getY();
        
        double threshold = 8.0;
        verticeSelecionado = null;
        editando = false;

        for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
            for (Ponto p : f.getPontos()) {
                if (p.distancia(new Ponto(px, py)) < threshold) {
                    verticeSelecionado = p;
                    editando = true;
                    ctx.registrarEstadoParaHistorico();
                    break;
                }
            }
            if (editando) break;
        }
    }

    @Override
    public void aoArrastarMouse(MouseEvent e, EditorContext ctx) {
        if (editando && verticeSelecionado != null) {
            double snapX = ctx.aplicarSnap(e.getX());
            double snapY = ctx.aplicarSnap(e.getY());
            verticeSelecionado.setX(snapX);
            verticeSelecionado.setY(snapY);
            ctx.requestRedraw();
        }
    }

    @Override
    public void aoSoltarMouse(MouseEvent e, EditorContext ctx) {
        if (editando) {
            editando = false;
            verticeSelecionado = null;
            ctx.requestStateUpdate();
        }
    }

    @Override
    public void aoClicar(MouseEvent e, EditorContext ctx) {}
}
