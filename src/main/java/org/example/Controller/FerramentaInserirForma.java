package org.example.Controller;

import javafx.scene.input.MouseEvent;
import org.example.Models.*;

public class FerramentaInserirForma implements Ferramenta {
    private String tipoForma = "Quadrado";
    private Ponto centroInsercao = null;
    private FormaGeometrica formaTemp = null;

    public void setTipoForma(String tipoForma) {
        this.tipoForma = tipoForma;
    }

    public String getTipoForma() {
        return tipoForma;
    }

    @Override
    public void aoPressionarMouse(MouseEvent e, EditorContext ctx) {
        double cx = ctx.aplicarSnap(e.getX());
        double cy = ctx.aplicarSnap(e.getY());
        centroInsercao = new Ponto(cx, cy);
        
        ctx.registrarEstadoParaHistorico();

        double raioInicial = 5.0;
        criarForma(raioInicial, ctx);
        
        if (formaTemp != null) {
            ctx.adicionarForma(formaTemp);
            ctx.getFormasSelecionadas().clear();
            ctx.selecionarForma(formaTemp);
        }
        ctx.requestRedraw();
    }

    private void criarForma(double raio, EditorContext ctx) {
        if ("Quadrado".equalsIgnoreCase(tipoForma)) {
            formaTemp = new Quadrado(centroInsercao, raio);
        } else if ("Circulo".equalsIgnoreCase(tipoForma)) {
            formaTemp = new Circulo(centroInsercao, raio);
        } else if ("Hexagono".equalsIgnoreCase(tipoForma)) {
            formaTemp = new Hexagono(centroInsercao, raio);
        }
        if (formaTemp != null) {
            formaTemp.setCorPreenchimentoHex(ctx.getCorPreenchimentoAtual());
            formaTemp.setCorBordaHex(ctx.getCorBordaAtual());
            formaTemp.setEspessuraBorda(ctx.getEspessuraBordaAtual());
        }
    }

    @Override
    public void aoArrastarMouse(MouseEvent e, EditorContext ctx) {
        if (centroInsercao == null || formaTemp == null) return;
        
        double curX = ctx.aplicarSnap(e.getX());
        double curY = ctx.aplicarSnap(e.getY());
        double dist = centroInsercao.distancia(new Ponto(curX, curY));
        double raio = Math.max(5.0, dist);

        ctx.removerForma(formaTemp);
        criarForma(raio, ctx);
        if (formaTemp != null) {
            ctx.adicionarForma(formaTemp);
            ctx.selecionarForma(formaTemp);
        }
        ctx.requestRedraw();
    }

    @Override
    public void aoSoltarMouse(MouseEvent e, EditorContext ctx) {
        centroInsercao = null;
        formaTemp = null;
        ctx.requestStateUpdate();
    }

    @Override
    public void aoClicar(MouseEvent e, EditorContext ctx) {}
}
