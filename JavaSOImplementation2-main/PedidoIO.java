public class PedidoIO {
    private int idProcesso;
    private int posicaoMemoria;
    private int posicaoVM;

    public PedidoIO(int idProcesso, int posicaoMemoria, int posicaoVM) {
        this.idProcesso = idProcesso;
        this.posicaoMemoria = posicaoMemoria;
        this.posicaoVM = posicaoVM;
    }

    public int getIdProcesso() {
        return idProcesso;
    }
    public void setIdProcesso(int idProcesso) {
        this.idProcesso = idProcesso;
    }
    public int getPosicaoMemoria() {
        return posicaoMemoria;
    }
    public void setPosicaoMemoria(int posicaoMemoria) {
        this.posicaoMemoria = posicaoMemoria;
    }
    public int getPosicaoVM() {
        return posicaoVM;
    }
    public void setPosicaoVM(int posicaoVM) {
        this.posicaoVM = posicaoVM;
    }
}
