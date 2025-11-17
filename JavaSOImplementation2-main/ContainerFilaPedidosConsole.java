import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ContainerFilaPedidosConsole {
    private static final Object object = new Object();
    private static volatile ContainerFilaPedidosConsole instance = null;

    private static Queue<PedidoIO> filaPedidosConsole = new ConcurrentLinkedQueue<PedidoIO>();
    private ContainerFilaPedidosConsole() {
    }
    public static ContainerFilaPedidosConsole getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (object) {
            if (instance == null) {
                instance = new ContainerFilaPedidosConsole();
            }
            return instance;
        }
    }
    public PedidoIO getPedidoFromFilaPedidosConsole() {
        return filaPedidosConsole.poll();
    }
    public void addPedido(PedidoIO PedidoIO){
        filaPedidosConsole.add(PedidoIO);
    }
}
