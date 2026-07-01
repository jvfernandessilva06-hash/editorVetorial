package org.example.Models;

import java.util.ArrayList;
import java.util.List;

public class GrupoFormas extends FormaBase {
    private List<FormaGeometrica> formas = new ArrayList<FormaGeometrica>();

    public GrupoFormas() {
        super();
        this.groupId = "Grupo_" + System.currentTimeMillis() + "_" + Math.round(Math.random() * 1000);
    }

    public void adicionarForma(FormaGeometrica f) {
        formas.add(f);
        f.setGroupId(this.groupId);
    }

    public void removerForma(FormaGeometrica f) {
        formas.remove(f);
        f.setGroupId("");
    }

    public List<FormaGeometrica> getFormas() {
        return this.formas;
    }

    @Override
    public void adicionarPonto(Ponto p) {
        throw new UnsupportedOperationException("Não é possível adicionar pontos diretamente a um grupo de formas.");
    }

    @Override
    public List<Ponto> getPontos() {
        List<Ponto> todosPontos = new ArrayList<Ponto>();
        for (FormaGeometrica f : formas) {
            todosPontos.addAll(f.getPontos());
        }
        return todosPontos;
    }

    @Override
    public int getQuantidadePontos() {
        int count = 0;
        for (FormaGeometrica f : formas) {
            count += f.getQuantidadePontos();
        }
        return count;
    }

    @Override
    public String getCorPreenchimentoHex() {
        if (formas.isEmpty()) return super.getCorPreenchimentoHex();
        return formas.get(0).getCorPreenchimentoHex();
    }

    @Override
    public void setCorPreenchimentoHex(String hex) {
        super.setCorPreenchimentoHex(hex);
        for (FormaGeometrica f : formas) {
            f.setCorPreenchimentoHex(hex);
        }
    }

    @Override
    public String getCorBordaHex() {
        if (formas.isEmpty()) return super.getCorBordaHex();
        return formas.get(0).getCorBordaHex();
    }

    @Override
    public void setCorBordaHex(String hex) {
        super.setCorBordaHex(hex);
        for (FormaGeometrica f : formas) {
            f.setCorBordaHex(hex);
        }
    }

    @Override
    public double getEspessuraBorda() {
        if (formas.isEmpty()) return super.getEspessuraBorda();
        return formas.get(0).getEspessuraBorda();
    }

    @Override
    public void setEspessuraBorda(double espessura) {
        super.setEspessuraBorda(espessura);
        for (FormaGeometrica f : formas) {
            f.setEspessuraBorda(espessura);
        }
    }

    @Override
    public void setGroupId(String groupId) {
        super.setGroupId(groupId);
        for (FormaGeometrica f : formas) {
            f.setGroupId(groupId);
        }
    }

    @Override
    public double calcularArea() {
        double area = 0;
        for (FormaGeometrica f : formas) {
            area += f.calcularArea();
        }
        return area;
    }

    @Override
    public double calcularPerimetro() {
        double perimetro = 0;
        for (FormaGeometrica f : formas) {
            perimetro += f.calcularPerimetro();
        }
        return perimetro;
    }

    @Override
    public Ponto getCentroide() {
        if (formas.isEmpty()) return new Ponto(0, 0);
        double sx = 0, sy = 0;
        int count = 0;
        for (FormaGeometrica f : formas) {
            Ponto c = f.getCentroide();
            sx += c.getX();
            sy += c.getY();
            count++;
        }
        return new Ponto(sx / count, sy / count);
    }

    @Override
    public boolean contemPonto(double px, double py) {
        for (FormaGeometrica f : formas) {
            if (f.contemPonto(px, py)) return true;
        }
        return false;
    }

    @Override
    public void transladar(double dx, double dy) {
        for (FormaGeometrica f : formas) {
            f.transladar(dx, dy);
        }
    }

    @Override
    public void escalar(double fator) {
        escalar(fator, getCentroide());
    }

    public void escalar(double fator, Ponto centro) {
        for (FormaGeometrica f : formas) {
            GeometriaUtils.escalarForma(f, centro, fator);
        }
    }

    @Override
    public void rotacionar(double anguloRadianos) {
        rotacionar(anguloRadianos, getCentroide());
    }

    public void rotacionar(double anguloRadianos, Ponto centro) {
        for (FormaGeometrica f : formas) {
            GeometriaUtils.rotacionarForma(f, centro, anguloRadianos);
        }
    }

    @Override
    public void cisalhar(double shx, double shy) {
        cisalhar(shx, shy, getCentroide());
    }

    public void cisalhar(double shx, double shy, Ponto centro) {
        for (FormaGeometrica f : formas) {
            GeometriaUtils.cisalharForma(f, centro, shx, shy);
        }
    }

    @Override
    public FormaGeometrica clonar() {
        GrupoFormas clone = new GrupoFormas();
        clone.corPreenchimentoHex = this.corPreenchimentoHex;
        clone.corBordaHex = this.corBordaHex;
        clone.espessuraBorda = this.espessuraBorda;
        clone.groupId = this.groupId;
        for (FormaGeometrica f : this.formas) {
            clone.adicionarForma(f.clonar());
        }
        return clone;
    }
}
