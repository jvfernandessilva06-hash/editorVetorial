package org.example.Controller;

import javafx.scene.input.MouseEvent;
import org.example.Models.FormaGeometrica;
import org.example.Models.GeometriaUtils;
import org.example.Models.Ponto;

public class FerramentaTransformar implements Ferramenta {
    private ModoFerramenta modo = ModoFerramenta.TRANSLACAO;
    private double lastX;
    private double lastY;
    private Ponto centroid = null;
    private boolean transformou = false;

    public void setModo(ModoFerramenta modo) {
        this.modo = modo;
    }

    public ModoFerramenta getModo() {
        return modo;
    }

    @Override
    public void aoPressionarMouse(MouseEvent e, EditorContext ctx) {
        if (ctx.getFormasSelecionadas().isEmpty()) return;
        
        lastX = e.getX();
        lastY = e.getY();
        transformou = false;
        
        double sx = 0, sy = 0;
        int count = 0;
        for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
            Ponto c = f.getCentroide();
            sx += c.getX();
            sy += c.getY();
            count++;
        }
        if (count > 0) {
            centroid = new Ponto(sx / count, sy / count);
        } else {
            centroid = new Ponto(e.getX(), e.getY());
        }
        
        ctx.registrarEstadoParaHistorico();
    }

    @Override
    public void aoArrastarMouse(MouseEvent e, EditorContext ctx) {
        if (ctx.getFormasSelecionadas().isEmpty() || centroid == null) return;

        double curX = e.getX();
        double curY = e.getY();
        double dx = curX - lastX;
        double dy = curY - lastY;
        
        transformou = true;

        if (modo == ModoFerramenta.TRANSLACAO) {
            double snapDx = ctx.aplicarSnap(dx);
            double snapDy = ctx.aplicarSnap(dy);
            for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
                f.transladar(snapDx, snapDy);
            }
            lastX += snapDx;
            lastY += snapDy;
        } else if (modo == ModoFerramenta.ESCALA) {
            double distLast = centroid.distancia(new Ponto(lastX, lastY));
            double distCur = centroid.distancia(new Ponto(curX, curY));
            if (distLast > 2.0) {
                double fator = distCur / distLast;
                for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
                    GeometriaUtils.escalarForma(f, centroid, fator);
                }
            }
            lastX = curX;
            lastY = curY;
        } else if (modo == ModoFerramenta.ROTACAO) {
            double a1 = Math.atan2(lastY - centroid.getY(), lastX - centroid.getX());
            double a2 = Math.atan2(curY - centroid.getY(), curX - centroid.getX());
            double deltaAngle = a2 - a1;
            for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
                GeometriaUtils.rotacionarForma(f, centroid, deltaAngle);
            }
            lastX = curX;
            lastY = curY;
        } else if (modo == ModoFerramenta.CISALHAMENTO) {
            double shx = dx / 100.0;
            double shy = dy / 100.0;
            for (FormaGeometrica f : ctx.getFormasSelecionadas()) {
                GeometriaUtils.cisalharForma(f, centroid, shx, shy);
            }
            lastX = curX;
            lastY = curY;
        }
        
        ctx.requestRedraw();
    }

    @Override
    public void aoSoltarMouse(MouseEvent e, EditorContext ctx) {
        if (transformou) {
            ctx.requestStateUpdate();
            transformou = false;
        }
    }

    @Override
    public void aoClicar(MouseEvent e, EditorContext ctx) {}
}
