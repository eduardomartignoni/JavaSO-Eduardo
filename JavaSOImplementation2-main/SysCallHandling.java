public class SysCallHandling {
    private HW hw; // referencia ao hw se tiver que setar algo
    private RunningProcessContainer runningProcessContainer = RunningProcessContainer.getInstance(); // contêiner do processo em execução
    private ContainerFilaBloqueadosConsole filaBloqueadosConsole = ContainerFilaBloqueadosConsole.getInstance(); // fila de bloqueados do console
    private ContainerFilaPedidosConsole filaPedidosConsole = ContainerFilaPedidosConsole.getInstance(); // fila de pedidos do console
    private SemaphoreEscalonador semaphoreEscalonador;
    private Console console; // Para debug apenas

    public SysCallHandling(HW _hw, SemaphoreEscalonador _semaphoreEscalonador, Console _console) {
        hw = _hw;
        semaphoreEscalonador = _semaphoreEscalonador;
        console = _console;
    }

    public void stop() { // chamada de sistema indicando final de programa
                         // nesta versao cpu simplesmente pára
        System.out.println("                                               SYSCALL STOP");
    }

    public void handle() { // chamada de sistema
                           // suporta somente IO, com parametros
                           // reg[8] = in ou out e reg[9] endereco do inteiro
        System.out.println("SYSCALL pars:  " + hw.cpu.reg[8] + " / " + hw.cpu.reg[9]);

        if (hw.cpu.reg[8] == 1) {
            // leitura ...
            System.out.print("IN:    ");
            if(GerenteMemoria.translate(hw.cpu.reg[9], runningProcessContainer.getRunningProcess().getTabelaPaginas()) == -1){
                System.out.println("  ERRO: Endereço inválido");
                hw.cpu.addIntPageFault(hw.cpu.reg[9]);
                hw.cpu.pc--; // decrementa o PC para não avançar na execução
                return;
            }else{
                runningProcessContainer.getRunningProcess().setContext(new Context(hw.cpu.pc, hw.cpu.reg));
                runningProcessContainer.getRunningProcess().setStatus(Status.BLOCKED);
                filaBloqueadosConsole.addProcessToFilaBloqueados(runningProcessContainer.getRunningProcess());
                filaPedidosConsole.addPedido(new PedidoIO(runningProcessContainer.getRunningProcess().getId(), 
                GerenteMemoria.translate(hw.cpu.reg[9], runningProcessContainer.getRunningProcess().getTabelaPaginas()),
                GerenteMemoria.translateVM(hw.cpu.reg[9], runningProcessContainer.getRunningProcess().getTabelaPaginas()))); // Adiciona o pedido de IO na fila de pedidos do console
                runningProcessContainer.removeRunningProcess();
                semaphoreEscalonador.signal();
            }
            
            // Adiciona na fila pedidos console
            // TODO: Continuar??
        } else if (hw.cpu.reg[8] == 2) {
            if(GerenteMemoria.translate(hw.cpu.reg[9], hw.cpu.getTabelaPaginas()) == -1){
                System.out.println("  ERRO: Endereço inválido");
                hw.cpu.addIntPageFault(hw.cpu.reg[9]);
                hw.cpu.pc--; // decrementa o PC para não avançar na execução
                return;
            } else{
                 // escrita - escreve o conteuodo da memoria na posicao dada em reg[9]
                System.out.println("OUT:   " + hw.mem.pos[GerenteMemoria.translate(hw.cpu.reg[9], hw.cpu.getTabelaPaginas())].p);
                console.addResposta(hw.mem.pos[GerenteMemoria.translate(hw.cpu.reg[9], hw.cpu.getTabelaPaginas())].p); // Adiciona a resposta no console
            }
           
        } else {
            System.out.println("  PARAMETRO INVALIDO");
        }
    }
}