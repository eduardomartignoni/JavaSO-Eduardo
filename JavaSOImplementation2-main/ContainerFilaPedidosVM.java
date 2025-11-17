import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ContainerFilaPedidosVM {
    private static final Object object = new Object();
    private static volatile ContainerFilaPedidosVM instance = null;
    private static Queue<PedidoVM> filaPedidosVM = new ConcurrentLinkedQueue<PedidoVM>();
    private ContainerFilaPedidosVM() {
    }
    public static ContainerFilaPedidosVM getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (object) {
            if (instance == null) {
                instance = new ContainerFilaPedidosVM();
            }
            return instance;
        }
    }

    public PedidoVM getPedidoFromFilaPedidosVM() {
        return filaPedidosVM.poll();
    }
    public void addPedido(PedidoVM pedidoVM) {
        filaPedidosVM.add(pedidoVM);
    }
    public Queue<PedidoVM> getFilaPedidosVM() {
        return filaPedidosVM;
    }
    public boolean isEmpty() {
        return filaPedidosVM.isEmpty();
    }
    public int size() {
        return filaPedidosVM.size();
    }
}
