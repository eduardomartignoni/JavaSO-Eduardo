public class Escalonador implements Runnable {
    private volatile boolean semaSch; // Flag para controlar o loop de execução
    private SemaphoreCPU semaphoreCPU; // Semáforo para controlar o acesso à CPU
    private CPU cpu; // Referência à CPU
    private ContainerFilaProntos filaProntos = ContainerFilaProntos.getInstance(); // Fila de processos prontos
    private RunningProcessContainer runningProcessContainer = RunningProcessContainer.getInstance(); // Contêiner de processo em execução

    public Escalonador(SemaphoreCPU _semaphoreCPU, CPU _cpu) {
        this.cpu = _cpu; // Recebe a CPU para definir o contexto do processo
        this.semaSch = false; // Espera o semáforo do escalonador ser liberado
        this.semaphoreCPU = _semaphoreCPU; // Recebe o semáforo da CPU
    }

    @Override
    public void run() {
        while(true){
            if(semaSch){
                escalona(); // Chama o método de escalonamento
                semaphoreCPU.signal(); // Sinaliza que a CPU pode ser executada
                waitSemaSch(); // Espera o semáforo do escalonador ser liberado
            }
        }
    }

    private ProcessControlBlock escalona(){
        if(filaProntos.isFilaProntosEmpty()){
            System.out.println("Escalonador: Fila de prontos vazia, aguardando novos processos.");
            cpu.pc = 0;
            cpu.setTabelaPaginas(null);
            return null;
        }
        ProcessControlBlock pcb = filaProntos.removeProcessFromFilaProntos(); // Pega o próximo processo da fila de prontos
        System.out.println("Escalonador: Escalonando processo com ID " + pcb.getId());
        if(pcb != null){
            cpu.setContext(pcb.getContext());
            cpu.setTabelaPaginas(pcb.getTabelaPaginas());
            pcb.setStatus(Status.RUNNING);
            runningProcessContainer.setRunningProcess(pcb); // Define o processo atual em execução
        }
        return pcb; // Retorna o processo escalonado
    }

    private void waitSemaSch(){
        semaSch = false; // Espera o semáforo do escalonador ser liberado
    }
    public void signalSemaSch(){
        semaSch = true;
    }
    
}
