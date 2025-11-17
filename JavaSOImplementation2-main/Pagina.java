public class Pagina {
    private int indexPrimaria;
    private int indexVM;

    public Pagina(int indexPrimaria, int indexVM) {
        this.indexPrimaria = indexPrimaria;
        this.indexVM = indexVM;
    }

    public int getIndexPrimaria() {
        return indexPrimaria;
    }

    public int getIndexVM() {
        return indexVM;
    }

    public void setIndexPrimaria(int indexPrimaria) {
        this.indexPrimaria = indexPrimaria;
    }

    @Override
    public String toString() {
        return "Pagina{" +
                "indexPrimaria=" + indexPrimaria +
                ", indexVM=" + indexVM +
                '}';
    }
}
