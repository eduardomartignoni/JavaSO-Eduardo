import Definicoes.Opcode;
import Definicoes.Word;

public class VM implements Runnable {
    public Word[] mem;

    private ContainerFilaPedidosVM filaPedidosVM = ContainerFilaPedidosVM.getInstance(); // fila de pedidos da VM
    private GerenteProcessos gerenteProcessos;
    private CPU cpu;

    public VM(int tamanhoMemoria, GerenteProcessos gerenteProcessos, CPU cpu) {
        mem = new Word[tamanhoMemoria];
        for (int i = 0; i < tamanhoMemoria; i++) {
            mem[i] = new Word(Opcode.___, -1, -1, -1); // Inicializa a memória com palavras vazias
        }
        this.cpu = cpu;
        this.gerenteProcessos = gerenteProcessos;
    }

    @Override
    public void run() {
        while(true){
            if(!filaPedidosVM.isEmpty()) {
                PedidoVM pedido = filaPedidosVM.getPedidoFromFilaPedidosVM();
                processaPedido(pedido);
            }
        }
    }

    private void processaPedido(PedidoVM pedido) {
        gerenteProcessos.handlePageFault(pedido);
        cpu.addIntRetPageFault(pedido.getId());
    }

}
