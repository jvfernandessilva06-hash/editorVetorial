package org.example.Controller;

import org.example.Models.*;
import java.util.ArrayList;
import java.util.List;

public class EditorContext {
    private List<FormaGeometrica> formas = new ArrayList<FormaGeometrica>();
    private List<FormaGeometrica> formasSelecionadas = new ArrayList<FormaGeometrica>();
    private Ferramenta ferramentaAtual;
    private boolean gridWrappingHabilitado = false;
    private double gridSize = 20.0;
    
    private HistoricoController historico = new HistoricoController();
    
    private String corPreenchimentoAtual = "#808080";
    private String corBordaAtual = "#000000";
    private double espessuraBordaAtual = 1.0;
    
    private boolean desenhandoSelecaoCaixa = false;
    private double selX1, selY1, selX2, selY2;

    public interface Listener {
        void onRedrawRequired();
        void onStateUpdated();
    }
    
    private List<Listener> listeners = new ArrayList<Listener>();

    public EditorContext() {
        this.ferramentaAtual = new FerramentaSelecionar();
    }

    public void addListener(Listener l) {
        listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    public void requestRedraw() {
        for (Listener l : listeners) {
            l.onRedrawRequired();
        }
    }

    public void requestStateUpdate() {
        for (Listener l : listeners) {
            l.onStateUpdated();
        }
    }

    public List<FormaGeometrica> getFormas() {
        return formas;
    }

    public void setFormas(List<FormaGeometrica> novasFormas) {
        this.formas = novasFormas;
        this.formasSelecionadas.clear();
        requestRedraw();
        requestStateUpdate();
    }

    public List<FormaGeometrica> getFormasSelecionadas() {
        return formasSelecionadas;
    }

    public void selecionarForma(FormaGeometrica f) {
        if (!formasSelecionadas.contains(f)) {
            formasSelecionadas.add(f);
        }
    }

    public void deselecionarForma(FormaGeometrica f) {
        formasSelecionadas.remove(f);
    }

    public void setFerramentaAtual(Ferramenta ferramenta) {
        this.ferramentaAtual = ferramenta;
    }

    public Ferramenta getFerramentaAtual() {
        return ferramentaAtual;
    }

    public boolean isGridWrappingHabilitado() {
        return gridWrappingHabilitado;
    }

    public void setGridWrappingHabilitado(boolean habilitado) {
        this.gridWrappingHabilitado = habilitado;
        requestRedraw();
    }

    public double getGridSize() {
        return gridSize;
    }

    public void setGridSize(double size) {
        this.gridSize = size;
        requestRedraw();
    }

    public double aplicarSnap(double valor) {
        if (gridWrappingHabilitado) {
            return Math.round(valor / gridSize) * gridSize;
        }
        return valor;
    }

    public void adicionarForma(FormaGeometrica f) {
        formas.add(f);
    }

    public void removerForma(FormaGeometrica f) {
        formas.remove(f);
        formasSelecionadas.remove(f);
    }

    public void registrarEstadoParaHistorico() {
        historico.registrarEstado(formas);
    }

    public void desfazer() {
        if (historico.canUndo()) {
            this.formas = historico.desfazer(this.formas);
            this.formasSelecionadas.clear();
            requestRedraw();
            requestStateUpdate();
        }
    }

    public void refazer() {
        if (historico.canRedo()) {
            this.formas = historico.refazer(this.formas);
            this.formasSelecionadas.clear();
            requestRedraw();
            requestStateUpdate();
        }
    }

    public boolean canUndo() {
        return historico.canUndo();
    }

    public boolean canRedo() {
        return historico.canRedo();
    }

    public String getCorPreenchimentoAtual() { return corPreenchimentoAtual; }
    public void setCorPreenchimentoAtual(String cor) {
        this.corPreenchimentoAtual = cor;
        if (!formasSelecionadas.isEmpty()) {
            registrarEstadoParaHistorico();
            for (FormaGeometrica f : formasSelecionadas) {
                f.setCorPreenchimentoHex(cor);
            }
            requestRedraw();
            requestStateUpdate();
        }
    }

    public String getCorBordaAtual() { return corBordaAtual; }
    public void setCorBordaAtual(String cor) {
        this.corBordaAtual = cor;
        if (!formasSelecionadas.isEmpty()) {
            registrarEstadoParaHistorico();
            for (FormaGeometrica f : formasSelecionadas) {
                f.setCorBordaHex(cor);
            }
            requestRedraw();
            requestStateUpdate();
        }
    }

    public double getEspessuraBordaAtual() { return espessuraBordaAtual; }
    public void setEspessuraBordaAtual(double espessura) {
        this.espessuraBordaAtual = espessura;
        if (!formasSelecionadas.isEmpty()) {
            registrarEstadoParaHistorico();
            for (FormaGeometrica f : formasSelecionadas) {
                f.setCorBordaHex(corBordaAtual);
                f.setEspessuraBorda(espessura);
            }
            requestRedraw();
            requestStateUpdate();
        }
    }

    public void trazerParaFrente() {
        if (formasSelecionadas.isEmpty()) return;
        registrarEstadoParaHistorico();
        
        List<FormaGeometrica> selecionados = new ArrayList<FormaGeometrica>(formasSelecionadas);
        formas.removeAll(selecionados);
        formas.addAll(selecionados);
        
        requestRedraw();
    }

    public void enviarParaTras() {
        if (formasSelecionadas.isEmpty()) return;
        registrarEstadoParaHistorico();
        
        List<FormaGeometrica> selecionados = new ArrayList<FormaGeometrica>(formasSelecionadas);
        formas.removeAll(selecionados);
        formas.addAll(0, selecionados);
        
        requestRedraw();
    }

    public void agruparSelecionados() {
        if (formasSelecionadas.size() < 2) return;
        registrarEstadoParaHistorico();

        GrupoFormas grupo = new GrupoFormas();
        
        int minIdx = formas.size();
        for (FormaGeometrica f : formasSelecionadas) {
            int idx = formas.indexOf(f);
            if (idx < minIdx) minIdx = idx;
        }

        for (FormaGeometrica f : formasSelecionadas) {
            grupo.adicionarForma(f);
            formas.remove(f);
        }

        if (minIdx > formas.size()) minIdx = formas.size();
        formas.add(minIdx, grupo);

        formasSelecionadas.clear();
        formasSelecionadas.add(grupo);

        requestRedraw();
        requestStateUpdate();
    }

    public void desagruparSelecionados() {
        if (formasSelecionadas.isEmpty()) return;
        
        List<FormaGeometrica> gruposADesagrupar = new ArrayList<FormaGeometrica>();
        for (FormaGeometrica f : formasSelecionadas) {
            if (f instanceof GrupoFormas) {
                gruposADesagrupar.add(f);
            }
        }

        if (gruposADesagrupar.isEmpty()) return;
        registrarEstadoParaHistorico();

        List<FormaGeometrica> novasSelecionadas = new ArrayList<FormaGeometrica>();

        for (FormaGeometrica g : gruposADesagrupar) {
            GrupoFormas grupo = (GrupoFormas) g;
            int idx = formas.indexOf(grupo);
            formas.remove(grupo);
            
            List<FormaGeometrica> filhos = new ArrayList<FormaGeometrica>(grupo.getFormas());
            for (FormaGeometrica f : filhos) {
                grupo.removerForma(f);
                formas.add(idx++, f);
                novasSelecionadas.add(f);
            }
        }

        formasSelecionadas.clear();
        formasSelecionadas.addAll(novasSelecionadas);

        requestRedraw();
        requestStateUpdate();
    }

    public void excluirSelecionados() {
        if (formasSelecionadas.isEmpty()) return;
        registrarEstadoParaHistorico();
        formas.removeAll(formasSelecionadas);
        formasSelecionadas.clear();
        requestRedraw();
        requestStateUpdate();
    }

    public void setSelecaoCaixa(double x1, double y1, double x2, double y2) {
        this.desenhandoSelecaoCaixa = true;
        this.selX1 = x1;
        this.selY1 = y1;
        this.selX2 = x2;
        this.selY2 = y2;
    }

    public void limparSelecaoCaixa() {
        this.desenhandoSelecaoCaixa = false;
    }

    public boolean isDesenhandoSelecaoCaixa() {
        return desenhandoSelecaoCaixa;
    }

    public double getSelX1() { return selX1; }
    public double getSelY1() { return selY1; }
    public double getSelX2() { return selX2; }
    public double getSelY2() { return selY2; }
}
