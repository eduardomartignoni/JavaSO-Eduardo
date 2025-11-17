import java.util.Scanner;

import Definicoes.Programs;
import Definicoes.Word;

public class Utilities {
    private HW hw;
    private VM vm;
    private Programs progs;
    private GerenteProcessos gerenteProcessos;
    private ContainerFilaBloqueadosConsole filaBloqueadosConsole;
    private ContainerFilaBloqueadosVM filaBloqueadosVM;
    private ContainerFilaProntos filaProntos;
    private RunningProcessContainer runningProcess;
    

    public Utilities(HW _hw, Programs _progs, GerenteProcessos _gerenteProcessos, VM _vm) {
        hw = _hw;
        progs = _progs;
        gerenteProcessos = _gerenteProcessos;
        vm = _vm;
        filaBloqueadosConsole = ContainerFilaBloqueadosConsole.getInstance();
        filaBloqueadosVM = ContainerFilaBloqueadosVM.getInstance();
        filaProntos = ContainerFilaProntos.getInstance();
        runningProcess = RunningProcessContainer.getInstance();
    }

    public void toggleTrace() {
        if(hw.cpu.debug == true) {
            hw.cpu.debug = false;
            System.out.println("Modo de depuração desativado.");
        } else {
            hw.cpu.debug = true;
            System.out.println("Modo de depuração ativado.");
        }
    }

    private boolean loadProgram(Word[] p) {
        return gerenteProcessos.criaProcesso(p); // cria processo com o programa p
    }

    // dump da memória
    public void dump(Word w) { // funcoes de DUMP nao existem em hardware - colocadas aqui para facilidade
        System.out.print("[ ");
        System.out.print(w.opc);
        System.out.print(", ");
        System.out.print(w.ra);
        System.out.print(", ");
        System.out.print(w.rb);
        System.out.print(", ");
        System.out.print(w.p);
        System.out.println("  ] ");
    }

    public void dumpProcess(int id){
        // Search process in the ready queue
        ProcessControlBlock process = null;
        for (int i = 0; i < filaProntos.getFilaProntosSize(); i++) {
            if (filaProntos.get(i).getId() == id) {
                process = filaProntos.get(i);
                break;
            }
        }
        // If not found in the ready queue, search in the blocked queue
        if (process == null) {
            for (int i = 0; i < filaBloqueadosConsole.getFilaBloqueadosSize(); i++) {
                if (filaBloqueadosConsole.get(i).getId() == id) {
                    process = filaBloqueadosConsole.get(i);
                    break;
                }
            }
        }
        // Check active
        if(runningProcess.getRunningProcess() != null && runningProcess.getRunningProcess().getId() == id) {
            process = runningProcess.getRunningProcess();
        }
        if(process != null){
            for (int i = 0; i < process.getProgram().length; i++) {
                System.out.print(i);
                System.out.print(":  ");
                dump(process.getProgram()[i]);
            }
        }
    }

    public void dump(int ini, int fim) {
        Word[] m = hw.mem.pos; // m[] é o array de posições memória do hw
        for (int i = ini; i < fim; i++) {
            System.out.print(i);
            System.out.print(":  ");
            dump(m[i]);
        }
    }

    public void dumpVM(int ini, int fim){
        Word[] m = vm.mem;
        for(int i = ini; i < fim; i++) {
            System.out.print(i);
            System.out.print(":  ");
            dump(m[i]);
        }
    }

    public void loadAndExec(Word[] p) {
        loadProgram(p); // carga do programa na memoria
        System.out.println("---------------------------------- programa carregado na memoria");
        dump(0, p.length); // dump da memoria nestas posicoes
        hw.cpu.setContext(new Context(0, new int[10])); // seta pc para endereço 0 - ponto de entrada dos programas
        System.out.println("---------------------------------- inicia execucao ");
        hw.cpu.run(); // cpu roda programa ate parar
        System.out.println("---------------------------------- memoria após execucao ");
        dump(0, p.length); // dump da memoria com resultado
    }

    public void newProgram() {
        String prog = optionsNewProgram();
        if (prog != null) {
            Word[] p = progs.retrieveProgram(prog);
            if (p != null) {
                loadProgram(p);
            } else {
                System.out.println("Programa " + prog + " não encontrado.");
            }
        } else {
            System.out.println("Opção inválida.");
        }
    }

    public String optionsNewProgram() {
        System.out.println("======================");
        System.out.println("Opções de novo programa:");
        System.out.println("0 - fatorial");
        System.out.println("1 - fatorialV2");
        System.out.println("2 - progMinimo");
        System.out.println("3 - fibonacci10");
        System.out.println("4 - fibonacci10v2");
        System.out.println("5 - fibonacciREAD");
        System.out.println("6 - PB");
        System.out.println("7 - PC");
        System.out.println("======================");
        System.out.print("Escolha uma opção: ");
        Scanner scanner = new Scanner(System.in);
        return handleOptions(scanner.nextInt());
    }

    public void ps(){
        System.out.println("Processo em execução:");
        ProcessControlBlock runningProcess = this.runningProcess.getRunningProcess();
        if (runningProcess != null) {
            runningProcess.printProcess();
        } else {
            System.out.println("Nenhum processo em execução.");
        }
        System.out.println("Processos na fila de prontos:");
        if(filaProntos.isFilaProntosEmpty()) {
            System.out.println("Nenhum processo na fila de prontos.");
        }
        for (int i = 0; i < filaProntos.getFilaProntosSize(); i++) {
            filaProntos.get(i).printProcess();
        }
        System.out.println("Processos na fila de bloqueados do console:");
        if(filaBloqueadosConsole.isFilaBloqueadosEmpty()) {
            System.out.println("Nenhum processo na fila de bloqueados.");
        }
        for (int i = 0; i < filaBloqueadosConsole.getFilaBloqueadosSize(); i++) {
            filaBloqueadosConsole.get(i).printProcess();
        }
        System.out.println("Processos na fila de bloqueados da VM:");
        if(filaBloqueadosVM.isFilaBloqueadosEmpty()) {
            System.out.println("Nenhum processo na fila de bloqueados da VM.");
        }
        for (int i = 0; i < filaBloqueadosVM.getFilaBloqueadosSize(); i++) {
            filaBloqueadosVM.get(i).printProcess();
        }
    }

    public String handleOptions(int option) {
        switch (option) {
            case 0:
                return "fatorial";
            case 1:
                return "fatorialV2";
            case 2:
                return "progMinimo";
            case 3:
                return "fibonacci10";
            case 4:
                return "fibonacci10v2";
            case 5:
                return "fibonacciREAD";
            case 6:
                return "PB";
            case 7:
                return "PC";
            default:
                return null;
        }
    }
}