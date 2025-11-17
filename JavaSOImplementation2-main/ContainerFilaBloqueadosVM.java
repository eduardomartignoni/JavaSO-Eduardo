import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ContainerFilaBloqueadosVM {
    private static final Object object = new Object();
    private static volatile ContainerFilaBloqueadosVM instance = null;
    private static volatile Queue<ProcessControlBlock> filaBloqueados = new ConcurrentLinkedQueue<ProcessControlBlock>();

    private ContainerFilaBloqueadosVM() {
    }
    public static ContainerFilaBloqueadosVM getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (object) {
            if (instance == null) {
                instance = new ContainerFilaBloqueadosVM();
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
    public ProcessControlBlock getProcessFromFilaBloqueados() {
        return filaBloqueados.peek();
    }
    public void killProcess(ProcessControlBlock pcb) {
        filaBloqueados.remove(pcb);
    }
    public boolean contains(ProcessControlBlock pcb) {
        return filaBloqueados.contains(pcb);
    }

    public ProcessControlBlock removeProcessFromFilaBloqueados(int id) {
        Iterator<ProcessControlBlock> iterator = filaBloqueados.iterator();
        ProcessControlBlock processToRemove = null;
        while(iterator.hasNext()) {
            ProcessControlBlock pcb = iterator.next();
            if (pcb.getId() == id) {
                processToRemove = pcb; // armazena o processo a ser removido
                iterator.remove(); // remove o processo da fila
            }
        }
        return processToRemove; // retorna o processo removido ou null
    }

    public int getFilaBloqueadosSize() {
        return filaBloqueados.size();
    }

    public ProcessControlBlock get(int index) {
        if (index < 0 || index >= filaBloqueados.size()) {
            return null; // índice inválido
        }
        return filaBloqueados.toArray(new ProcessControlBlock[0])[index];
    }

    public boolean isFilaBloqueadosEmpty() {
        return filaBloqueados.isEmpty();
    }
}