package org.example.Service;

import org.example.Models.FormaGeometrica;
import java.io.*;
import java.util.List;

public class PersistenciaService {

    public static class DadosSalvos implements Serializable {
        private static final long serialVersionUID = 1L;
        private List<FormaGeometrica> formas;
        private boolean gridHabilitado;
        private double gridSize;

        public DadosSalvos(List<FormaGeometrica> formas, boolean gridHabilitado, double gridSize) {
            this.formas = formas;
            this.gridHabilitado = gridHabilitado;
            this.gridSize = gridSize;
        }

        public List<FormaGeometrica> getFormas() { return formas; }
        public boolean isGridHabilitado() { return gridHabilitado; }
        public double getGridSize() { return gridSize; }
    }

    public static void salvar(File arquivo, List<FormaGeometrica> formas, boolean gridHabilitado, double gridSize) throws IOException {
        ObjectOutputStream oos = null;
        try {
            FileOutputStream fos = new FileOutputStream(arquivo);
            oos = new ObjectOutputStream(fos);
            DadosSalvos dados = new DadosSalvos(formas, gridHabilitado, gridSize);
            oos.writeObject(dados);
        } finally {
            if (oos != null) {
                oos.close();
            }
        }
    }

    public static DadosSalvos carregar(File arquivo) throws IOException, ClassNotFoundException {
        ObjectInputStream ois = null;
        try {
            FileInputStream fis = new FileInputStream(arquivo);
            ois = new ObjectInputStream(fis);
            return (DadosSalvos) ois.readObject();
        } finally {
            if (ois != null) {
                ois.close();
            }
        }
    }
}
