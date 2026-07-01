package org.example.Models;

public class Hexagono extends Poligono {
    private Ponto centro;
    private double raio;

    public Hexagono(Ponto centro, double raio) {
        super();
        this.centro = centro.clonar();
        this.raio = raio;
        atualizarPontos();
    }

    private void atualizarPontos() {
        this.pontos.clear();
        for (int i = 0; i < 6; i++) {
            double angulo = i * Math.PI / 3; // 0, 60, 120, 180, 240, 300 degrees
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
        Hexagono clone = new Hexagono(this.centro.clonar(), this.raio);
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
