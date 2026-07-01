package org.example.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class FormaBase implements FormaGeometrica, Serializable {
    protected List<Ponto> pontos = new ArrayList<Ponto>();
    protected String corPreenchimentoHex = "#FFFFFF";
    protected String corBordaHex = "#000000";
    protected double espessuraBorda = 1.0;
    protected String groupId = "";

    @Override
    public void adicionarPonto(Ponto p) {
        this.pontos.add(p);
    }

    @Override
    public List<Ponto> getPontos() {
        return this.pontos;
    }

    @Override
    public int getQuantidadePontos() {
        return this.pontos.size();
    }

    @Override
    public String getCorPreenchimentoHex() {
        return this.corPreenchimentoHex;
    }

    @Override
    public void setCorPreenchimentoHex(String hex) {
        this.corPreenchimentoHex = hex;
    }

    @Override
    public String getCorBordaHex() {
        return this.corBordaHex;
    }

    @Override
    public void setCorBordaHex(String hex) {
        this.corBordaHex = hex;
    }

    @Override
    public double getEspessuraBorda() {
        return this.espessuraBorda;
    }

    @Override
    public void setEspessuraBorda(double espessura) {
        this.espessuraBorda = espessura;
    }

    @Override
    public String getGroupId() {
        return this.groupId;
    }

    @Override
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    @Override
    public void transladar(double dx, double dy) {
        for (Ponto p : pontos) {
            p.mover(dx, dy);
        }
    }

    @Override
    public Ponto getCentroide() {
        if (pontos.isEmpty()) return new Ponto(0, 0);
        double sx = 0, sy = 0;
        for (Ponto p : pontos) {
            sx += p.getX();
            sy += p.getY();
        }
        return new Ponto(sx / pontos.size(), sy / pontos.size());
    }

    @Override
    public void escalar(double fator) {
        Ponto c = getCentroide();
        for (Ponto p : pontos) {
            double nx = c.getX() + (p.getX() - c.getX()) * fator;
            double ny = c.getY() + (p.getY() - c.getY()) * fator;
            p.setX(nx);
            p.setY(ny);
        }
    }

    @Override
    public void rotacionar(double anguloRadianos) {
        Ponto c = getCentroide();
        double cos = Math.cos(anguloRadianos);
        double sin = Math.sin(anguloRadianos);
        for (Ponto p : pontos) {
            double dx = p.getX() - c.getX();
            double dy = p.getY() - c.getY();
            double nx = c.getX() + (dx * cos - dy * sin);
            double ny = c.getY() + (dx * sin + dy * cos);
            p.setX(nx);
            p.setY(ny);
        }
    }

    @Override
    public void cisalhar(double shx, double shy) {
        Ponto c = getCentroide();
        for (Ponto p : pontos) {
            double dx = p.getX() - c.getX();
            double dy = p.getY() - c.getY();
            double nx = p.getX() + shx * dy;
            double ny = p.getY() + shy * dx;
            p.setX(nx);
            p.setY(ny);
        }
    }

    @Override
    public abstract FormaGeometrica clonar();
}
