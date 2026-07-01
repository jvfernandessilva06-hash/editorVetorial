package org.example.Controller;

import javafx.scene.input.MouseEvent;
import org.example.Models.FormaGeometrica;
import org.example.Models.Ponto;

public class FerramentaSelecionar implements Ferramenta {
    private boolean arrastandoCaixa = false;
    private double selecaoStartX;
    private double selecaoStartY;
    
    // Attributes for dragging shapes
    private boolean arrastandoFormas = false;
    private double lastX;
    private double lastY;
    private boolean transformou = false;

    @Override
    public void aoPressionarMouse(MouseEvent e, EditorContext ctx) {
        double px = e.getX();
        double py = e.getY();
        
        FormaGeometrica formaClicada = null;
        for (int i = ctx.getFormas().size() - 1; i >= 0; i--) {
            FormaGeometrica f = ctx.getFormas().get(i);
            if (f.contemPonto(px, py)) {
                formaClicada = f;
                break;
            }
        }

        if (formaClicada != null) {
            if (e.isControlDown()) {
                if (ctx.getFormasSelecionadas().contains(formaClicada)) {
                    ctx.deselecionarForma(formaClicada);
                } else {
                    ctx.selecionarForma(formaClicada);
                }
                arrastandoFormas = false;
            } else {
                if (!ctx.getFormasSelecionadas().contains(formaClicada)) {
                    ctx.getFormasSelecionadas().clear();
                    ctx.selecionarForma(formaClicada);
                }
                
                // Start dragging forms
                arrastandoFormas = true;
                lastX = px;
                lastY = py;
                transformou = false;
                ctx.registrarEstadoParaHistorico(); // Save history state before moving
            }
            arrastandoCaixa = false;
        } else {
            if (!e.isControlDown()) {
                ctx.getFormasSelecionadas().clear();
            }
            arrastandoCaixa = true;
            arrastandoFormas = false;
            selecaoStartX = px;
            selecaoStartY = py;
        }
        ctx.requestRedraw();
    }

    @Override
    public void aoArrastarMouse(MouseEvent e, EditorContext ctx) {
        if (arrastandoFormas) {
            double curX = e.getX();
            double curY = e.getY();
            double dx = curX - lastX;
            double dy = curY - lastY;
            
            // Apply snap to grid
            double snapDx = ctx.aplicarSnap(dx);
            double snapDy = ctx.aplicarSnap(dy);
            
            if (Math.abs(snapDx) > 0.001 || Math.abs(snapDy) > 0.001) {
                transformou = true;
                for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
                    f.transladar(snapDx, snapDy);
                }
                // Only advance the drag anchor by the amount we actually moved (to keep snap working!)
                lastX += snapDx;
                lastY += snapDy;
                ctx.requestRedraw();
            }
        } else if (arrastandoCaixa) {
            double curX = e.getX();
            double curY = e.getY();
            
            ctx.setSelecaoCaixa(selecaoStartX, selecaoStartY, curX, curY);
            
            double minX = Math.min(selecaoStartX, curX);
            double minY = Math.min(selecaoStartY, curY);
            double maxX = Math.max(selecaoStartX, curX);
            double maxY = Math.max(selecaoStartY, curY);
            
            if (!e.isControlDown()) {
                ctx.getFormasSelecionadas().clear();
            }
            for (FormaGeometrica f : ctx.getFormas()) {
                boolean containsAny = false;
                for (Ponto p : f.getPontos()) {
                    if (p.getX() >= minX && p.getX() <= maxX && p.getY() >= minY && p.getY() <= maxY) {
                        containsAny = true;
                        break;
                    }
                }
                if (containsAny) {
                    ctx.selecionarForma(f);
                }
            }
            ctx.requestRedraw();
        }
    }

    @Override
    public void aoSoltarMouse(MouseEvent e, EditorContext ctx) {
        if (arrastandoCaixa) {
            arrastandoCaixa = false;
            ctx.limparSelecaoCaixa();
            ctx.requestRedraw();
        } else if (arrastandoFormas) {
            arrastandoFormas = false;
            if (transformou) {
                ctx.requestStateUpdate();
                transformou = false;
            }
        }
    }

    @Override
    public void aoClicar(MouseEvent e, EditorContext ctx) {}
}
