package org.example.Controller;

import org.example.Models.FormaGeometrica;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class HistoricoController {
    private Stack<List<FormaGeometrica>> undoStack = new Stack<List<FormaGeometrica>>();
    private Stack<List<FormaGeometrica>> redoStack = new Stack<List<FormaGeometrica>>();

    public void registrarEstado(List<FormaGeometrica> formas) {
        List<FormaGeometrica> copia = clonarLista(formas);
        undoStack.push(copia);
        redoStack.clear();
    }

    public List<FormaGeometrica> desfazer(List<FormaGeometrica> formasAtuais) {
        if (undoStack.isEmpty()) {
            return formasAtuais;
        }
        redoStack.push(clonarLista(formasAtuais));
        return undoStack.pop();
    }

    public List<FormaGeometrica> refazer(List<FormaGeometrica> formasAtuais) {
        if (redoStack.isEmpty()) {
            return formasAtuais;
        }
        undoStack.push(clonarLista(formasAtuais));
        return redoStack.pop();
    }

    private List<FormaGeometrica> clonarLista(List<FormaGeometrica> original) {
        List<FormaGeometrica> copia = new ArrayList<FormaGeometrica>();
        for (FormaGeometrica f : original) {
            copia.add(f.clonar());
        }
        return copia;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
