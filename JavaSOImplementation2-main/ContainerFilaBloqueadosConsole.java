import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ContainerFilaBloqueadosConsole {
    private static final Object object = new Object();
    private static volatile ContainerFilaBloqueadosConsole instance = null;

    private static Queue<ProcessControlBlock> filaBloqueados = new ConcurrentLinkedQueue<ProcessControlBlock>();
    private ContainerFilaBloqueadosConsole() {
    }
    public static ContainerFilaBloqueadosConsole getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (object) {
            if (instance == null) {
                instance = new ContainerFilaBloqueadosConsole();
            }
            return instance;
        }
    }
    public Queue<ProcessControlBlock> getFilaBloqueados() {
        return filaBloqueados;
    }
    public void addProcessToFilaBloqueados(ProcessControlBlock pcb) {
        filaBloqueados.add(pcb);
    }
    public ProcessControlBlock getProcessFromFilaBloqueados() {
        return filaBloqueados.peek();
    }
    public ProcessControlBlock removeProcessFromFilaBloqueados(int id) {
        ProcessControlBlock pcb = getProcessFromFilaBloqueados();
        if (pcb != null && pcb.getId() == id) {
            filaBloqueados.poll();
            return pcb;
        }
        return null; // ou lançar uma exceção se preferir
    }
    public ProcessControlBlock removeProcessFromFilaBloqueados() {
        return filaBloqueados.poll();
    }
    public boolean isFilaBloqueadosEmpty() {
        return filaBloqueados.isEmpty();
    }
    public int getFilaBloqueadosSize() {
        return filaBloqueados.size();
    }
    public ProcessControlBlock getProcessById(int id) {
        for (ProcessControlBlock pcb : filaBloqueados) {
            if (pcb.getId() == id) {
                return pcb;
            }
        }
        return null; // ou lançar uma exceção se preferir
    }
    public boolean contains(int id) {
        for (ProcessControlBlock pcb : filaBloqueados) {
            if (pcb.getId() == id) {
                return true;
            }
        }
        return false; // ou lançar uma exceção se preferir
    }
    public boolean contains(ProcessControlBlock pcb) {
        return filaBloqueados.contains(pcb);
    }
    public void killProcess(ProcessControlBlock pcb) {
        filaBloqueados.remove(pcb);
    }
    public ProcessControlBlock get(int index) {
        if (index < 0 || index >= filaBloqueados.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds for filaBloqueados");
        }
        return filaBloqueados.stream().skip(index).findFirst().orElse(null);
    }
}