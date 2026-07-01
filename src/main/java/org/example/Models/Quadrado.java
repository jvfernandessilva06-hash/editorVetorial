package org.example.Models;

public class Quadrado extends Poligono {
    private Ponto centro;
    private double raio;

    public Quadrado(Ponto centro, double raio) {
        super();
        this.centro = centro.clonar();
        this.raio = raio;
        atualizarPontos();
    }

    private void atualizarPontos() {
        this.pontos.clear();
        for (int i = 0; i < 4; i++) {
            double angulo = Math.PI / 4 + i * Math.PI / 2;
            double px = centro.getX() + raio * Math.cos(angulo);
            double py = centro.getY() + raio * Math.sin(angulo);
            super.adicionarPonto(new Ponto(px, py));
        }
    }

    @Override
    public void adicionarPonto(Ponto p) {
        throw new UnsupportedOperationException("Não é possível adicionar pontos a uma forma regular pré-definida.");
    }

    @Override
    public FormaGeometrica clonar() {
        Quadrado clone = new Quadrado(this.centro.clonar(), this.raio);
        clone.corPreenchimentoHex = this.corPreenchimentoHex;
        clone.corBordaHex = this.corBordaHex;
        clone.espessuraBorda = this.espessuraBorda;
        clone.groupId = this.groupId;
        
        clone.pontos.clear();
        for (Ponto p : this.pontos) {
            clone.pontos.add(p.clonar());
        }
        return clone;
    }
}
