import java.util.Iterator;
import java.util.List;

public class InterruptHandling {
    private HW hw; // referencia ao hw se tiver que setar algo
    private GerenteProcessos gerenteProcessos;
    private ContainerFilaProntos filaProntos = ContainerFilaProntos.getInstance(); // fila de prontos
    private ContainerFilaBloqueadosConsole filaBloqueadosConsole = ContainerFilaBloqueadosConsole.getInstance(); // fila
                                                                                                                 // de
                                                                                                                 // bloqueados
                                                                                                                 // do
                                                                                                                 // console
    private ContainerFilaBloqueadosVM filaBloqueadosVM = ContainerFilaBloqueadosVM.getInstance(); // fila de bloqueados
                                                                                                  // da VM
    private ContainerFilaPedidosVM filaPedidosVM = ContainerFilaPedidosVM.getInstance(); // fila de pedidos da VM
    private RunningProcessContainer runningProcessContainer = RunningProcessContainer.getInstance(); // container do
                                                                                                     // processo atual
    private SemaphoreEscalonador semaphoreEscalonador; // semáforo do escalonador
    private boolean liberaSemaforoEscalonador = false; // flag para liberar semáforo do escalonador

    public InterruptHandling(HW _hw, GerenteProcessos _gerenteProcessos, SemaphoreEscalonador _semaphoreEscalonador) {
        semaphoreEscalonador = _semaphoreEscalonador;
        gerenteProcessos = _gerenteProcessos;
        hw = _hw;
    }

    public void handle(List<Interrupts> irpt) {
        if (irpt.contains(Interrupts.intRetIO)) {
            Iterator<Interrupts> it = irpt.iterator();
            while (it.hasNext()) {
                Interrupts ipt = it.next();
                if (ipt == Interrupts.intRetIO) {
                    hw.cpu.getRetIOId();
                    ProcessControlBlock process = gerenteProcessos.getProcessById(hw.cpu.getRetIOId());
                    if (process != null) {
                        if (process.getStatus() == Status.BLOCKED) {
                            process.setStatus(Status.READY); // muda o status do processo para pronto
                            filaProntos.addProcessToFilaProntos(
                                    filaBloqueadosConsole.removeProcessFromFilaBloqueados(process.getId())); // Tira de
                                                                                                             // blocked
                                                                                                             // e vai
                                                                                                             // para
                                                                                                             // ready
                        }
                    }
                    it.remove(); // remove a interrupção de retorno de IO da lista
                }
            }
        }
        if (irpt.contains(Interrupts.intRetPageFault)) {
            Iterator<Interrupts> it = irpt.iterator();
            while (it.hasNext()) {
                Interrupts ipt = it.next();
                if (ipt == Interrupts.intRetPageFault) {
                    int pid = hw.cpu.getRetPageFaultId();     
                    gerenteProcessos.getProcessById(pid).setStatus(Status.READY); // muda o status do processo para pronto
                    ProcessControlBlock pcb = filaBloqueadosVM.removeProcessFromFilaBloqueados(pid);
                    System.out.println("Tabela paginas do processo " + pcb.getId() + "depois do page fault: " + pcb.getTabelaPaginas().toString());
                    filaProntos.addProcessToFilaProntos(pcb); // Tira de blocked e vai para ready
                    it.remove(); // remove a interrupção de retorno de Page Fault da lista
                }
            }
        }
        if (irpt.contains(Interrupts.intPageFault)) {
            handlePageFault();
            irpt.remove(Interrupts.intPageFault); // remove para nao tratar novamente
        }
        if (irpt.contains(Interrupts.intSTOP)) {
            handleStopInterrupt();
            irpt.remove(Interrupts.intSTOP); // remove para nao tratar novamente
        }
        if (irpt.contains(Interrupts.intEnderecoInvalido)) {
            handleEnderecoInvalido();
            irpt.remove(Interrupts.intEnderecoInvalido); // remove para nao tratar novamente
        }
        if (irpt.contains(Interrupts.intInstrucaoInvalida)) {
            handleInstrucaoInvalida();
            irpt.remove(Interrupts.intInstrucaoInvalida); // remove para nao tratar novamente
        }
        if (irpt.contains(Interrupts.intOverflow)) {
            handleOverflow();
            irpt.remove(Interrupts.intOverflow); // remove para nao tratar novamente
        }
        if (irpt.contains(Interrupts.intTimer)) {
            handleTimer();
            irpt.remove(Interrupts.intTimer); // remove para nao tratar novamente
        }
        // Por fim -> libera o semáforo do escalonador se necessário
        if (liberaSemaforoEscalonador) {
            liberaSemaforoEscalonador();
        } else {
            liberaSemaforoCPU();
        }
    }

    private void handlePageFault() {
        ProcessControlBlock runningProcess = runningProcessContainer.getRunningProcess();
        System.out.println("Tabela paginas do processo " + runningProcess.getId() + "antes do page fault: " + runningProcess.getTabelaPaginas().toString());
        if (runningProcess != null) {
            runningProcess.setContext(new Context(hw.cpu.pc, hw.cpu.reg)); // atualiza o contexto do processo
            runningProcess.setStatus(Status.BLOCKED); // muda o status do processo para bloqueado
            filaBloqueadosVM.addProcessToFilaBloqueados(runningProcess); // adiciona o processo à fila de bloqueados da
                                                                         // VM
            int indexPag = hw.cpu.pageFaultPC/gerenteProcessos.getGerenteMemoria().getTamPags(); // calcula a página
            int pag = hw.cpu.getTabelaPaginas().get(indexPag).getIndexVM(); // pega o índice da página na tabela de páginas
            filaPedidosVM.addPedido(new PedidoVM(runningProcess.getId(), pag));
            runningProcessContainer.setRunningProcess(null);
            hw.cpu.pc = 0; // reseta o PC da CPU
            hw.cpu.setTabelaPaginas(null);// reseta a tabela de páginas da CPU
            hw.cpu.pageFaultPC = -1; // reseta o PC de Page Fault
            liberaSemaforoEscalonador = true; // sinaliza que deve liberar o semáforo do escalonador
        }
    }

    private void handleEnderecoInvalido() {
        mataProcessoAtual();
        setLiberaSemaforoEscalonador();
    }

    private void handleStopInterrupt() {
        mataProcessoAtual();
        setLiberaSemaforoEscalonador();
    }

    private void handleInstrucaoInvalida() {
        mataProcessoAtual();
        setLiberaSemaforoEscalonador();
    }

    private void handleOverflow() {
        mataProcessoAtual();
        setLiberaSemaforoEscalonador();
    }

    private void handleTimer() {
        mandaAtualParaProntos();
        setLiberaSemaforoEscalonador();
    }

    private void mandaAtualParaProntos() {
        ProcessControlBlock runningProcess = runningProcessContainer.getRunningProcess();
        if (runningProcess != null) {
            if (runningProcess.getStatus() == Status.RUNNING) {
                runningProcess.setStatus(Status.READY);
                runningProcess.setContext(new Context(hw.cpu.pc, hw.cpu.reg)); // atualiza o contexto do processo
                runningProcessContainer.setRunningProcess(null); // limpa o processo atual
                filaProntos.addProcessToFilaProntos(runningProcess);
            } else {
                System.out.println("O processo atual não está em estado RUNNING.");
            }
        }
        hw.cpu.pc = 0;
    }

    private void mataProcessoAtual() {
        runningProcessContainer.getRunningProcess().setContext(new Context(hw.cpu.pc, hw.cpu.reg)); // atualiza o
                                                                                                    // contexto do
                                                                                                    // processo
        runningProcessContainer.getRunningProcess().setStatus(Status.FINISHED); // marca o processo como finalizado
        gerenteProcessos.finalizaProcesso(runningProcessContainer.getRunningProcess().getId()); // finaliza o processo
        if (runningProcessContainer.getRunningProcess() != null) {
            runningProcessContainer.setRunningProcess(null); // limpa o processo atual
        }
        hw.cpu.pc = 0;
    }

    private void setLiberaSemaforoEscalonador() {
        if (!liberaSemaforoEscalonador) {
            liberaSemaforoEscalonador = true;
        }
    }

    private void liberaSemaforoEscalonador() {
        liberaSemaforoEscalonador = false; // reseta a flag
        semaphoreEscalonador.signal();
        // TODO: Implementar lógica para liberar semáforo do escalonador
    }

    private void liberaSemaforoCPU() {
        hw.cpu.semaCPUSignal(); // libera o semáforo da CPU
        System.out.println("Semáforo da CPU liberado.");
    }
}