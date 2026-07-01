package org.example.Controller;

import javafx.scene.input.MouseEvent;
import org.example.Models.Poligono;
import org.example.Models.Ponto;

public class FerramentaDesenhar implements Ferramenta {
    private Poligono poligonoTemp = null;

    @Override
    public void aoPressionarMouse(MouseEvent e, EditorContext ctx) {
        double x = ctx.aplicarSnap(e.getX());
        double y = ctx.aplicarSnap(e.getY());
        Ponto p = new Ponto(x, y);

        if (poligonoTemp == null) {
            ctx.registrarEstadoParaHistorico();
            poligonoTemp = new Poligono();
            poligonoTemp.setCorPreenchimentoHex(ctx.getCorPreenchimentoAtual());
            poligonoTemp.setCorBordaHex(ctx.getCorBordaAtual());
            poligonoTemp.setEspessuraBorda(ctx.getEspessuraBordaAtual());
            ctx.adicionarForma(poligonoTemp);
        }

        poligonoTemp.adicionarPonto(p);
        ctx.requestRedraw();
    }

    @Override
    public void aoArrastarMouse(MouseEvent e, EditorContext ctx) {}

    @Override
    public void aoSoltarMouse(MouseEvent e, EditorContext ctx) {}

    @Override
    public void aoClicar(MouseEvent e, EditorContext ctx) {
        if (e.getClickCount() == 2 && poligonoTemp != null) {
            if (poligonoTemp.getQuantidadePontos() >= 3) {
                poligonoTemp = null;
                ctx.requestStateUpdate();
            } else {
                ctx.removerForma(poligonoTemp);
                poligonoTemp = null;
                ctx.requestRedraw();
            }
        }
    }
}
