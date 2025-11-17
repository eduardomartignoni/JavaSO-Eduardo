public class PedidoVM {
    private int id;
    private int pagina;
    //private int frameDestino;

    public PedidoVM(int id, int pagina) {
        this.id = id;
        this.pagina = pagina;
        //this.frameDestino = frameDestino;
    }

    public int getId() {
        return id;
    }

    public int getPagina() {
        return pagina;
    }

    // public int getFrameDestino() {
    //     return frameDestino;
    // }
}
