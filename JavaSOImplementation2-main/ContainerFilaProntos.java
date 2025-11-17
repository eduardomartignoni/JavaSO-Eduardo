import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ContainerFilaProntos {
    private static final Object object = new Object();
    private static volatile ContainerFilaProntos instance = null;

    private static Queue<ProcessControlBlock> filaProntos = new ConcurrentLinkedQueue<ProcessControlBlock>();

    private ContainerFilaProntos(){
    }

    public static ContainerFilaProntos getInstance(){
        if(instance != null){
            return instance;
        }
        synchronized (object) {
            if(instance == null){
                instance = new ContainerFilaProntos();
            }
            return instance;
        }
    }

    public Queue<ProcessControlBlock> getFilaProntos() {
        return filaProntos;
    }
    public void addProcessToFilaProntos(ProcessControlBlock pcb) {
        filaProntos.add(pcb);
    }
    public ProcessControlBlock removeProcessFromFilaProntos() {
        return filaProntos.poll();
    }
    public boolean isFilaProntosEmpty() {
        return filaProntos.isEmpty();
    }
    public int getFilaProntosSize() {
        return filaProntos.size();
    }
    public boolean contains(ProcessControlBlock pcb) {
        return filaProntos.contains(pcb);
    }
    public ProcessControlBlock getProcessById(int id) {
        for (ProcessControlBlock pcb : filaProntos) {
            if (pcb.getId() == id) {
                return pcb;
            }
        }
        return null; // ou lançar uma exceção se preferir
    }
    public boolean contains(int id) {
        for (ProcessControlBlock pcb : filaProntos) {
            if (pcb.getId() == id) {
                return true;
            }
        }
        return false; // ou lançar uma exceção se preferir
    }
    public void killProcess(ProcessControlBlock pcb) {
        filaProntos.remove(pcb);
    }
    public ProcessControlBlock get(int index) {
        if (index < 0 || index >= filaProntos.size()) {
            throw new IndexOutOfBoundsException("Index out of bounds for filaProntos");
        }
        return filaProntos.stream().skip(index).findFirst().orElse(null);
    }
}