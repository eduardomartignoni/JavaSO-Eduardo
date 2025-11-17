// Conhecido por Shell, Programas e Handle STOP, Overflow e Acesso Indevido
// Conhece GM, memória e fila de prontos

// Cria processo
// Finaliza processo

// TODO: Salvar na memoria -> TEM QUE SER AQUI

import java.util.List;

import Definicoes.Opcode;
import Definicoes.Word;

public class GerenteProcessos {
    private int pidCounter = 0; // Contador de PIDs para processos
    private boolean deleteProcess = false; // Flag para teste
    private RunningProcessContainer runningProcessContainer;
    private ContainerFilaProntos filaProntos;
    private ContainerFilaBloqueadosConsole filaBloqueadosConsole;
    private ContainerFilaBloqueadosVM filaBloqueadosVM;
    private GerenteMemoria gerenteMemoria;
    private SemaphoreEscalonador semaphoreEscalonador;
    private Word[] memoria;
    private Word[] vm;

    public GerenteProcessos(GerenteMemoria gerenteMemoria, Word[] memoria, SemaphoreEscalonador semaphoreEscalonador) {
        filaBloqueadosConsole = ContainerFilaBloqueadosConsole.getInstance();
        filaBloqueadosVM = ContainerFilaBloqueadosVM.getInstance();
        runningProcessContainer = RunningProcessContainer.getInstance();
        filaProntos = ContainerFilaProntos.getInstance();
        this.semaphoreEscalonador = semaphoreEscalonador;
        this.gerenteMemoria = gerenteMemoria;
        this.memoria = memoria;
    }

    public void setVM(Word[] vm) {
        this.vm = vm;
    }
    
    public boolean criaProcesso(Word[] programa) {
        int nroPalavras = programa.length;
        List<Pagina> tabelaPaginas = gerenteMemoria.aloca(nroPalavras);
        if (tabelaPaginas == null) {
            System.out.println("Memória insuficiente para alocar o processo.");
            return false;
        }
        for (int i = 0; i < tabelaPaginas.size(); i++) {
            // Copia o programa para a memória virtual
            int startIndex = tabelaPaginas.get(i).getIndexVM() * gerenteMemoria.getTamPags();
            int endIndex = Math.min(startIndex + gerenteMemoria.getTamPags(), vm.length);

            int progStart = i * gerenteMemoria.getTamPags();
            int memIndex = startIndex;
            int progIndex = progStart;

            while (memIndex < endIndex && progIndex < programa.length) {
                vm[memIndex] = programa[progIndex];
                memIndex++;
                progIndex++;
            }
            // Carrega páginas alocadas
            if(tabelaPaginas.get(i).getIndexPrimaria() != -1){
                int startIndexMemoria = tabelaPaginas.get(i).getIndexPrimaria() * gerenteMemoria.getTamPags();
                int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

                int memPrimariaIndex = startIndexMemoria;
                int progPrimariaIndex = progStart;

                while (memPrimariaIndex < endIndexMemoria && progPrimariaIndex < programa.length) {
                    memoria[memPrimariaIndex] = programa[progPrimariaIndex];
                    memPrimariaIndex++;
                    progPrimariaIndex++;
                }
            }
        }
        ProcessControlBlock pcb = new ProcessControlBlock(pidCounter, tabelaPaginas, programa);
        pidCounter++;
        filaProntos.getFilaProntos().add(pcb);
        if(runningProcessContainer.getRunningProcess() == null) {
            semaphoreEscalonador.signal();
        }
        return true;
    }

    public void finalizaProcesso(int id) {
        ProcessControlBlock pcb = getProcessById(id);
        if (pcb == null) {
            System.out.println("Processo com ID " + id + " não encontrado.");
            return;
        }
        // Modo debug
        if (!deleteProcess) {
            return;
        }
        // Remove das filas
        if(runningProcessContainer.getRunningProcess() == pcb){
            runningProcessContainer.removeRunningProcess();
        } else if(filaProntos.contains(pcb)){
            filaProntos.killProcess(pcb);
        } else if(filaBloqueadosConsole.contains(pcb)){
            filaBloqueadosConsole.killProcess(pcb);
        } else if(filaBloqueadosVM.contains(pcb)){
            filaBloqueadosVM.killProcess(pcb);
        }
        else {
            System.out.println("Processo não encontrado nas filas.");
            return;
        }
        List<Pagina> tabelaPaginas = pcb.getTabelaPaginas();
        // Descarrega memoria
        for(int i = 0; i < tabelaPaginas.size(); i++) {
            int startIndex = tabelaPaginas.get(i).getIndexPrimaria() * gerenteMemoria.getTamPags();
            int endIndex = Math.min(startIndex + gerenteMemoria.getTamPags(), memoria.length);
            for (int j = startIndex; j < endIndex; j++) {
                memoria[j] = null; // Limpa a memória alocada
            }
        }
        // Libera as páginas
        gerenteMemoria.desaloca(tabelaPaginas);
        System.out.println("Processo finalizado e memória desalocada.");
    }

    public ProcessControlBlock getProcessById(int id) {
        if(runningProcessContainer.getRunningProcess() != null && runningProcessContainer.getRunningProcess().getId() == id) {
            return runningProcessContainer.getRunningProcess();
        } if(filaBloqueadosConsole.contains(id)) {
            return filaBloqueadosConsole.getProcessById(id);
        } if(filaBloqueadosVM.contains(id)) {
            ProcessControlBlock process = filaBloqueadosVM.getProcessById(id);
            return process;
        } if(filaProntos.contains(id)) {
            return filaProntos.getProcessById(id);
        }
        return null; // Processo não encontrado
    }

    public void handlePageFault(PedidoVM pedidoVM) {
        int swap = gerenteMemoria.requestPaginaMemoriaPrimaria();
        swap(swap, pedidoVM);
    }

    public GerenteMemoria getGerenteMemoria() {
        return gerenteMemoria;
    }

    public void swap(int index, PedidoVM pedidoVM) {
        for(ProcessControlBlock pcb : filaProntos.getFilaProntos()) {
            for(Pagina pagina : pcb.getTabelaPaginas()) {
                if(pagina.getIndexPrimaria() == index){
                    int startIndexVM = pagina.getIndexVM() * gerenteMemoria.getTamPags();
                    int endIndexVM = Math.min(startIndexVM + gerenteMemoria.getTamPags(), vm.length);
                    
                    int startIndexMemoria = index * gerenteMemoria.getTamPags();
                    int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

                    for (int i = startIndexVM, j = startIndexMemoria; i < endIndexVM && j < endIndexMemoria; i++, j++) {
                        vm[i] = memoria[j]; // Copia da memória para a VM
                        memoria[j] = new Word(Opcode.___, -1, -1, -1); // Limpa a memória
                    }
                    pagina.setIndexPrimaria(-1); // Marca a página como não alocada
                }
            }
        }
        for(ProcessControlBlock pcb : filaBloqueadosConsole.getFilaBloqueados()) {
            for(Pagina pagina : pcb.getTabelaPaginas()) {
                if(pagina.getIndexPrimaria() == index){
                    int startIndexVM = pagina.getIndexVM() * gerenteMemoria.getTamPags();
                    int endIndexVM = Math.min(startIndexVM + gerenteMemoria.getTamPags(), vm.length);
                    
                    int startIndexMemoria = index * gerenteMemoria.getTamPags();
                    int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

                    for (int i = startIndexVM, j = startIndexMemoria; i < endIndexVM && j < endIndexMemoria; i++, j++) {
                        vm[i] = memoria[j]; // Copia da memória para a VM
                        memoria[j] = new Word(Opcode.___, -1, -1, -1); // Limpa a memória
                    }
                    pagina.setIndexPrimaria(-1); // Marca a página como não alocada
                }
            }
        }
        for(ProcessControlBlock pcb : filaBloqueadosVM.getFilaBloqueados()) {
            for(Pagina pagina : pcb.getTabelaPaginas()) {
                if(pagina.getIndexPrimaria() == index){
                    int startIndexVM = pagina.getIndexVM() * gerenteMemoria.getTamPags();
                    int endIndexVM = Math.min(startIndexVM + gerenteMemoria.getTamPags(), vm.length);
                    
                    int startIndexMemoria = index * gerenteMemoria.getTamPags();
                    int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

                    for (int i = startIndexVM, j = startIndexMemoria; i < endIndexVM && j < endIndexMemoria; i++, j++) {
                        vm[i] = memoria[j]; // Copia da memória para a VM
                        memoria[j] = new Word(Opcode.___, -1, -1, -1); // Limpa a memória
                    }
                    pagina.setIndexPrimaria(-1); // Marca a página como não alocada
                }
            }
        }
        ProcessControlBlock pcb = runningProcessContainer.getRunningProcess();
        if(pcb != null) {
            for(Pagina pagina : pcb.getTabelaPaginas()) {
                if(pagina.getIndexPrimaria() == index){
                    int startIndexVM = pagina.getIndexVM() * gerenteMemoria.getTamPags();
                    int endIndexVM = Math.min(startIndexVM + gerenteMemoria.getTamPags(), vm.length);

                    int startIndexMemoria = index * gerenteMemoria.getTamPags();
                    int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

                    for (int i = startIndexVM, j = startIndexMemoria; i < endIndexVM && j < endIndexMemoria; i++, j++) {
                        vm[i] = memoria[j]; // Copia da memória para a VM
                        memoria[j] = new Word(Opcode.___, -1, -1, -1); // Limpa a memória
                    }
                    pagina.setIndexPrimaria(-1); // Marca a página como não alocada
                }
            }
        }
        // Removeu a pagina antiga e salvou
        int startIndexMemoria = index * gerenteMemoria.getTamPags();
        int endIndexMemoria = Math.min(startIndexMemoria + gerenteMemoria.getTamPags(), memoria.length);

        ProcessControlBlock process = getProcessById(pedidoVM.getId());
        int pag = pedidoVM.getPagina();
        for(Pagina pagina: process.getTabelaPaginas()){
            if(pagina.getIndexVM() == pag){
                pagina.setIndexPrimaria(index);
            }
        }

        int startIndexVM = pag * gerenteMemoria.getTamPags();
        int endIndexVM = Math.min(startIndexVM + gerenteMemoria.getTamPags(), vm.length);

        for (int i = startIndexVM, j = startIndexMemoria; i < endIndexVM && j < endIndexMemoria; i++, j++) {
            memoria[j] = vm[i]; // Copia da VM para a memória
        }
    }
}
