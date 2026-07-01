package org.example.Models;

import java.util.ArrayList;
import java.util.List;

public class Poligono extends FormaBase {

    public Poligono() {
        super();
    }

    @Override
    public double calcularArea() {
        int n = pontos.size();
        if (n < 3) return 0.0;
        double soma = 0;
        for (int i = 0; i < n - 1; i++) {
            soma += (pontos.get(i).getX() * pontos.get(i+1).getY() - pontos.get(i+1).getX() * pontos.get(i).getY());
        }
        soma += (pontos.get(n-1).getX() * pontos.get(0).getY() - pontos.get(0).getX() * pontos.get(n-1).getY());
        return Math.abs(soma) / 2.0;
    }

    @Override
    public double calcularPerimetro() {
        int n = pontos.size();
        if (n < 2) return 0.0;
        double perimetro = 0;
        for (int i = 0; i < n; i++) {
            Ponto p1 = pontos.get(i);
            Ponto p2 = pontos.get((i + 1) % n);
            perimetro += p1.distancia(p2);
        }
        return perimetro;
    }

    @Override
    public boolean contemPonto(double px, double py) {
        int n = pontos.size();
        if (n < 3) {
            if (n == 2) {
                return isNearSegment(px, py, pontos.get(0).getX(), pontos.get(0).getY(), 
                                     pontos.get(1).getX(), pontos.get(1).getY(), 5.0);
            }
            return false;
        }

        boolean contem = false;
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Ponto pi = pontos.get(i);
            Ponto pj = pontos.get(j);
            if (((pi.getY() > py) != (pj.getY() > py)) &&
                (px < (pj.getX() - pi.getX()) * (py - pi.getY()) / (pj.getY() - pi.getY()) + pi.getX())) {
                contem = !contem;
            }
        }

        if (!contem) {
            for (int i = 0; i < n; i++) {
                Ponto p1 = pontos.get(i);
                Ponto p2 = pontos.get((i + 1) % n);
                if (isNearSegment(px, py, p1.getX(), p1.getY(), p2.getX(), p2.getY(), 5.0)) {
                    return true;
                }
            }
        }

        return contem;
    }

    private boolean isNearSegment(double px, double py, double x1, double y1, double x2, double y2, double threshold) {
        double l2 = (x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1);
        if (l2 == 0) return Math.hypot(px - x1, py - y1) < threshold;
        double t = ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / l2;
        t = Math.max(0, Math.min(1, t));
        double projectionX = x1 + t * (x2 - x1);
        double projectionY = y1 + t * (y2 - y1);
        return Math.hypot(px - projectionX, py - projectionY) < threshold;
    }

    @Override
    public FormaGeometrica clonar() {
        Poligono clone = new Poligono();
        clone.corPreenchimentoHex = this.corPreenchimentoHex;
        clone.corBordaHex = this.corBordaHex;
        clone.espessuraBorda = this.espessuraBorda;
        clone.groupId = this.groupId;
        for (Ponto p : this.pontos) {
            clone.adicionarPonto(p.clonar());
        }
        return clone;
    }
}
