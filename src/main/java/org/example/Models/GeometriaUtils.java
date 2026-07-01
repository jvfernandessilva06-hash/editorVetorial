package org.example.Models;

public class GeometriaUtils {

    public static Ponto escalarPonto(Ponto p, Ponto centro, double fator) {
        double nx = centro.getX() + (p.getX() - centro.getX()) * fator;
        double ny = centro.getY() + (p.getY() - centro.getY()) * fator;
        return new Ponto(nx, ny);
    }

    public static Ponto rotacionarPonto(Ponto p, Ponto centro, double angulo) {
        double cos = Math.cos(angulo);
        double sin = Math.sin(angulo);
        double dx = p.getX() - centro.getX();
        double dy = p.getY() - centro.getY();
        double nx = centro.getX() + (dx * cos - dy * sin);
        double ny = centro.getY() + (dx * sin + dy * cos);
        return new Ponto(nx, ny);
    }

    public static Ponto cisalharPonto(Ponto p, Ponto centro, double shx, double shy) {
        double dx = p.getX() - centro.getX();
        double dy = p.getY() - centro.getY();
        double nx = p.getX() + shx * dy;
        double ny = p.getY() + shy * dx;
        return new Ponto(nx, ny);
    }

    public static void escalarForma(FormaGeometrica forma, Ponto centro, double fator) {
        if (forma instanceof GrupoFormas) {
            ((GrupoFormas) forma).escalar(fator, centro);
        } else if (forma instanceof Circulo) {
            Circulo c = (Circulo) forma;
            Ponto cp = c.getPontos().get(0);
            Ponto ncp = escalarPonto(cp, centro, fator);
            cp.setX(ncp.getX());
            cp.setY(ncp.getY());
            c.setRaio(c.getRaio() * fator);
        } else {
            for (Ponto p : forma.getPontos()) {
                Ponto np = escalarPonto(p, centro, fator);
                p.setX(np.getX());
                p.setY(np.getY());
            }
        }
    }

    public static void rotacionarForma(FormaGeometrica forma, Ponto centro, double angulo) {
        if (forma instanceof GrupoFormas) {
            ((GrupoFormas) forma).rotacionar(angulo, centro);
        } else if (forma instanceof Circulo) {
            Circulo c = (Circulo) forma;
            Ponto cp = c.getPontos().get(0);
            Ponto ncp = rotacionarPonto(cp, centro, angulo);
            cp.setX(ncp.getX());
            cp.setY(ncp.getY());
        } else {
            for (Ponto p : forma.getPontos()) {
                Ponto np = rotacionarPonto(p, centro, angulo);
                p.setX(np.getX());
                p.setY(np.getY());
            }
        }
    }

    public static void cisalharForma(FormaGeometrica forma, Ponto centro, double shx, double shy) {
        if (forma instanceof GrupoFormas) {
            ((GrupoFormas) forma).cisalhar(shx, shy, centro);
        } else if (forma instanceof Circulo) {
            Circulo c = (Circulo) forma;
            Ponto cp = c.getPontos().get(0);
            Ponto ncp = cisalharPonto(cp, centro, shx, shy);
            cp.setX(ncp.getX());
            cp.setY(ncp.getY());
            c.setRaio(c.getRaio() * (1.0 + Math.abs(shx) + Math.abs(shy)) / 2.0);
        } else {
            for (Ponto p : forma.getPontos()) {
                Ponto np = cisalharPonto(p, centro, shx, shy);
                p.setX(np.getX());
                p.setY(np.getY());
            }
        }
    }
}
