package org.example.Models;

public class Circulo extends FormaBase {
    private double raio;

    public Circulo(Ponto centro, double raio) {
        super();
        this.pontos.add(centro.clonar());
        this.raio = raio;
    }

    public double getRaio() {
        return this.raio;
    }

    public void setRaio(double raio) {
        this.raio = raio;
    }

    @Override
    public void adicionarPonto(Ponto p) {
        throw new UnsupportedOperationException("Não é possível adicionar pontos adicionais a um círculo.");
    }

    @Override
    public double calcularArea() {
        return Math.PI * raio * raio;
    }

    @Override
    public double calcularPerimetro() {
        return 2.0 * Math.PI * raio;
    }

    @Override
    public Ponto getCentroide() {
        return pontos.get(0);
    }

    @Override
    public boolean contemPonto(double px, double py) {
        Ponto centro = pontos.get(0);
        double dist = centro.distancia(new Ponto(px, py));
        return dist <= (raio + 4.0);
    }

    @Override
    public void escalar(double fator) {
        this.raio *= fator;
    }

    @Override
    public void rotacionar(double anguloRadianos) {
    }

    @Override
    public void cisalhar(double shx, double shy) {
        this.raio *= (1.0 + Math.abs(shx) + Math.abs(shy)) / 2.0;
    }

    @Override
    public FormaGeometrica clonar() {
        Circulo clone = new Circulo(pontos.get(0).clonar(), this.raio);
        clone.corPreenchimentoHex = this.corPreenchimentoHex;
        clone.corBordaHex = this.corBordaHex;
        clone.espessuraBorda = this.espessuraBorda;
        clone.groupId = this.groupId;
        return clone;
    }
}
