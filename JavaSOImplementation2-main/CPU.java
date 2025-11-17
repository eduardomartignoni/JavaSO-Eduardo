import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import Definicoes.Opcode;
import Definicoes.Word;

public class CPU implements Runnable {
    private int maxInt; // valores maximo e minimo para inteiros nesta cpu
    private int minInt;
    private List<Pagina> tabelaPaginas;
    // CONTEXTO da CPU ...
    public int pc; // ... composto de program counter, TODO: Change to private
    private Word ir; // instruction register,
    public int[] reg; // registradores da CPU, TODO: Change to private
    private List<Interrupts> irpt; // durante instrucao, interrupcao pode ser sinalizada
    private Queue<Integer> retIOIds;
    public int pageFaultPC = -1;
    // FIM CONTEXTO DA CPU: tudo que precisa sobre o estado de um processo para
    // executa-lo
    // nas proximas versoes isto pode modificar
    private boolean semaInterno = false; // semáforo interno para controle de concorrência

    private Word[] m; // m é o array de memória "física", CPU tem uma ref a m para acessar

    private InterruptHandling ih; // significa desvio para rotinas de tratamento de Int - se int ligada, desvia
    private SysCallHandling sysCall; // significa desvio para tratamento de chamadas de sistema

    private boolean cpuStop; // flag para parar CPU - caso de interrupcao que acaba o processo, ou chamada
                             // stop -
                             // nesta versao acaba o sistema no fim do prog

    // auxilio aa depuração
    private List<Integer> pidRetPageFault;
    public boolean debug; // se true entao mostra cada instrucao em execucao
    private Utilities u; // para debug (dump)
    private int timer; // timer, usado para interrupcao de tempo
    private volatile boolean semaCPU = false; // Comeca false esperando escalonador liberar a CPU

    public CPU(Memory _mem, boolean _debug) { // ref a MEMORIA passada na criacao da CPU
        maxInt = 32767; // capacidade de representacao modelada
        minInt = -32767; // se exceder deve gerar interrupcao de overflow
        m = _mem.pos; // usa o atributo 'm' para acessar a memoria, só para ficar mais pratico
        m[0] = new Word(Opcode.NOP, -1, -1, -1); // primeira posicao da memoria é NOP
        reg = new int[10]; // aloca o espaço dos registradores - regs 8 e 9 usados somente para IO
        irpt = new ArrayList<Interrupts>();
        retIOIds = new LinkedList<Integer>();
        pidRetPageFault = new ArrayList<Integer>();

        debug = _debug; // se true, print da instrucao em execucao

    }

    public void setAddressOfHandlers(InterruptHandling _ih, SysCallHandling _sysCall) {
        ih = _ih; // aponta para rotinas de tratamento de int
        sysCall = _sysCall; // aponta para rotinas de tratamento de chamadas de sistema
    }

    public void setUtilities(Utilities _u) {
        u = _u; // aponta para rotinas utilitárias - fazer dump da memória na tela
    }

    public void setTabelaPaginas(List<Pagina> tabelaPaginas) {
        this.tabelaPaginas = tabelaPaginas;
    }

    public List<Pagina> getTabelaPaginas() {
        return tabelaPaginas;
    }

    // verificação de enderecamento
    private boolean legal(int e) { // todo acesso a memoria tem que ser verificado se é válido -
                                   // aqui no caso se o endereco é um endereco valido em toda memoria
        if (e >= 0) {
            return true;
        } else {
            irpt.add(Interrupts.intEnderecoInvalido); // se nao for liga interrupcao no meio da exec da instrucao
            return false;
        }
    }

    private boolean testOverflow(int v) { // toda operacao matematica deve avaliar se ocorre overflow
        if ((v < minInt) || (v > maxInt)) {
            irpt.add(Interrupts.intOverflow); // se houver liga interrupcao no meio da exec da instrucao
            return false;
        }
        ;
        return true;
    }

    public void setContext(Context context) { // usado para setar o contexto da cpu para rodar um processo
        // [ nesta versao é somente colocar o PC na posicao 0 ]
        reg = context.getRegisters();
        pc = context.getPc(); // pc cfe endereco logico
        irpt.clear(); // limpa a lista de interrupcoes TODO: ATENCAO AQUI (normalmente zerava
                      // interrupts)
    }

    public void addIntPageFault(int pc){
        System.out.println("CPU: Adicionando interrupção de page fault para o PC " + pc);
        irpt.add(Interrupts.intPageFault); // adiciona interrupcao de page fault
        pageFaultPC = pc; // guarda o PC para tratar depois
    }

    public void addIntRetIO(int pid) {
        irpt.add(Interrupts.intRetIO); // TODO: So isso?
        retIOIds.add(pid);
    }

    public void addIntRetPageFault(int pid) {
        System.out.println("CPU: Adicionando interrupção de retorno de page fault para o processo com PID " + pid);
        irpt.add(Interrupts.intRetPageFault); // adiciona interrupcao de retorno de page fault
        pidRetPageFault.add(pid); // guarda o pid do processo que retornou da page fault
    }

    public int getRetIOId() {
        if (!retIOIds.isEmpty()) {
            return retIOIds.poll(); // retorna o primeiro da fila e remove
        }
        return -1; // se não houver, retorna -1
    }

    public int getRetPageFaultId() {
        if (!pidRetPageFault.isEmpty()) {
            return pidRetPageFault.remove(0); // retorna o primeiro da lista e remove
        }
        return -1; // se não houver, retorna -1
    }

    private void semaCPUWait() {
        semaCPU = false; // espera o semáforo da CPU ser liberado
    }

    public void semaCPUSignal() {
        semaCPU = true; // sinaliza que a CPU pode ser executada
    }

    public void run() { // execucao da CPU supoe que o contexto da CPU, vide acima,
                        // esta devidamente setado
        
        while (true) {
            if (semaCPU) { // se semáforo da CPU estiver livre, executa
                try {
                    Thread.sleep(500);
                } catch (Exception e) {
                    // TODO: handle exception
                }
                if (debug) {
                    System.out.println("CPU: Iniciando execução com PC em " + pc);
                }
                // --------------------------------------------------------------------------------------------------
                // FASE DE FETCH
                if (legal(pc)) { // pc valido
                    if (tabelaPaginas == null) {
                        ir = m[pc]; // para o NOP
                    } else {
                        int translatePc = GerenteMemoria.translate(pc, tabelaPaginas);
                        if (translatePc == -1) {
                            irpt.add(Interrupts.intPageFault);
                            pageFaultPC = pc; // guarda o PC para tratar depois
                        } else {
                            ir = m[GerenteMemoria.translate(pc, tabelaPaginas)]; // <<<<<<<<<<<< AQUI faz FETCH - busca
                                                                                 // posicao da memoria apontada por pc,
                            // guarda em ir
                            // resto é dump de debug
                        }

                    }

                    if (debug) {
                        System.out.print("                                              regs: ");
                        for (int i = 0; i < 10; i++) {
                            System.out.print(" r[" + i + "]:" + reg[i]);
                        }
                        System.out.println();
                    }
                    if (debug) {
                        System.out.print("                      pc: " + pc + "       exec: ");
                        u.dump(ir);
                    }

                    // --------------------------------------------------------------------------------------------------
                    // FASE DE EXECUCAO DA INSTRUCAO CARREGADA NO ir
                    if (pageFaultPC != -1) {
                    } else {
                        switch (ir.opc) { // conforme o opcode (código de operação) executa

                            // Instrucoes de Busca e Armazenamento em Memoria
                            case LDI: // Rd ← k veja a tabela de instrucoes do HW simulado para entender a semantica
                                      // da instrucao
                                reg[ir.ra] = ir.p;
                                pc++;
                                break;
                            case LDD: // Rd <- [A]
                                if (legal(ir.p)) {
                                    int translatedAddress = GerenteMemoria.translate(ir.p, tabelaPaginas);
                                    if (translatedAddress == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = ir.p; // guarda o PC para tratar depois
                                    } else {
                                        reg[ir.ra] = m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p;
                                        pc++;
                                    }
                                }
                                break;
                            case LDX: // RD <- [RS] // NOVA
                                if (legal(reg[ir.rb])) {
                                    int translatedAddress = GerenteMemoria.translate(reg[ir.rb], tabelaPaginas);
                                    if (translatedAddress == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = reg[ir.rb]; // guarda o PC para tratar depois
                                    } else {
                                        reg[ir.ra] = m[GerenteMemoria.translate(reg[ir.rb], tabelaPaginas)].p;
                                        pc++;
                                    }
                                }
                                break;
                            case STD: // [A] ← Rs
                                if (legal(ir.p)) {
                                    if (GerenteMemoria.translate(ir.p, tabelaPaginas) == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = ir.p; // guarda o PC para tratar depois
                                    } else {
                                        m[GerenteMemoria.translate(ir.p, tabelaPaginas)].opc = Opcode.DATA;
                                        m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p = reg[ir.ra];
                                        pc++;
                                        if (debug) {
                                            System.out.print("                                  ");
                                            u.dump(GerenteMemoria.translate(ir.p, tabelaPaginas),
                                                    GerenteMemoria.translate(ir.p + 1, tabelaPaginas));
                                        }
                                    }
                                }
                                break;
                            case STX: // [Rd] ←Rs
                                if (legal(reg[ir.ra])) {
                                    if (GerenteMemoria.translate(reg[ir.ra], tabelaPaginas) == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = reg[ir.ra]; // guarda o PC para tratar depois
                                    } else {
                                        m[GerenteMemoria.translate(reg[ir.ra], tabelaPaginas)].opc = Opcode.DATA;
                                        m[GerenteMemoria.translate(reg[ir.ra], tabelaPaginas)].p = reg[ir.rb];
                                        pc++;
                                    }
                                }
                                break;
                            case MOVE: // RD <- RS
                                reg[ir.ra] = reg[ir.rb];
                                pc++;
                                break;
                            // Instrucoes Aritmeticas
                            case ADD: // Rd ← Rd + Rs
                                reg[ir.ra] = reg[ir.ra] + reg[ir.rb];
                                testOverflow(reg[ir.ra]);
                                pc++;
                                break;
                            case ADDI: // Rd ← Rd + k
                                reg[ir.ra] = reg[ir.ra] + ir.p;
                                testOverflow(reg[ir.ra]);
                                pc++;
                                break;
                            case SUB: // Rd ← Rd - Rs
                                reg[ir.ra] = reg[ir.ra] - reg[ir.rb];
                                testOverflow(reg[ir.ra]);
                                pc++;
                                break;
                            case SUBI: // RD <- RD - k // NOVA
                                reg[ir.ra] = reg[ir.ra] - ir.p;
                                testOverflow(reg[ir.ra]);
                                pc++;
                                break;
                            case MULT: // Rd <- Rd * Rs
                                reg[ir.ra] = reg[ir.ra] * reg[ir.rb];
                                testOverflow(reg[ir.ra]);
                                pc++;
                                break;

                            // Instrucoes JUMP
                            case JMP: // PC <- k
                                pc = ir.p;
                                break;
                            case JMPIM: // PC <- [A]
                                if (GerenteMemoria.translate(ir.p, tabelaPaginas) == -1) {
                                    irpt.add(Interrupts.intPageFault);
                                    pageFaultPC = ir.p; // guarda o PC para tratar depois
                                } else {
                                    pc = m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p;
                                }
                                break;
                            case JMPIG: // If Rc > 0 Then PC ← Rs Else PC ← PC +1
                                if (reg[ir.rb] > 0) {
                                    pc = reg[ir.ra];
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIGK: // If RC > 0 then PC <- k else PC++
                                if (reg[ir.rb] > 0) {
                                    pc = ir.p;
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPILK: // If RC < 0 then PC <- k else PC++
                                if (reg[ir.rb] < 0) {
                                    pc = ir.p;
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIEK: // If RC = 0 then PC <- k else PC++
                                if (reg[ir.rb] == 0) {
                                    pc = ir.p;
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIL: // if Rc < 0 then PC <- Rs Else PC <- PC +1
                                if (reg[ir.rb] < 0) {
                                    pc = reg[ir.ra];
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIE: // If Rc = 0 Then PC <- Rs Else PC <- PC +1
                                if (reg[ir.rb] == 0) {
                                    pc = reg[ir.ra];
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIGM: // If RC > 0 then PC <- [A] else PC++
                                if (legal(ir.p)) {
                                    if (reg[ir.rb] > 0) {
                                        if (GerenteMemoria.translate(ir.p, tabelaPaginas) == -1) {
                                            irpt.add(Interrupts.intPageFault);
                                            pageFaultPC = ir.p; // guarda o PC para tratar depois
                                        } else {
                                            pc = m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p;
                                        }
                                    } else {
                                        pc++;
                                    }
                                }
                                break;
                            case JMPILM: // If RC < 0 then PC <- k else PC++
                                if (reg[ir.rb] < 0) {
                                    if (GerenteMemoria.translate(ir.p, tabelaPaginas) == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = ir.p; // guarda o PC para tratar depois
                                    } else {
                                        pc = m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p;
                                    }
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIEM: // If RC = 0 then PC <- k else PC++
                                if (reg[ir.rb] == 0) {
                                    if (GerenteMemoria.translate(ir.p, tabelaPaginas) == -1) {
                                        irpt.add(Interrupts.intPageFault);
                                        pageFaultPC = ir.p; // guarda o PC para tratar depois
                                    } else {
                                        pc = m[GerenteMemoria.translate(ir.p, tabelaPaginas)].p;
                                    }
                                } else {
                                    pc++;
                                }
                                break;
                            case JMPIGT: // If RS>RC then PC <- k else PC++
                                if (reg[ir.ra] > reg[ir.rb]) {
                                    pc = ir.p;
                                } else {
                                    pc++;
                                }
                                break;

                            case DATA: // pc está sobre área supostamente de dados
                                irpt.add(Interrupts.intInstrucaoInvalida);
                                break;

                            // Chamadas de sistema
                            case SYSCALL:
                                pc++;
                                sysCall.handle(); // <<<<< aqui desvia para rotina de chamada de sistema, no momento so
                                                  // temos IO
                                break;

                            case STOP: // por enquanto, para execucao
                                sysCall.stop();
                                irpt.add(Interrupts.intSTOP); // liga interrupcao de parada
                                semaCPUWait();
                                break;

                            case NOP:
                                System.out.println("NOP - No Operation");
                                break; // NOP - No Operation, não faz nada, só incrementa o PC

                            // Inexistente
                            default:
                                irpt.add(Interrupts.intInstrucaoInvalida);
                                break;
                        }
                    }
                }
                timer++; // incrementa o timer, usado para interrupcao de tempo
                if (timer > 5) {
                    irpt.add(Interrupts.intTimer); // liga interrupcao de tempo
                    timer = 0; // reseta o timer
                }
                // --------------------------------------------------------------------------------------------------
                // VERIFICA INTERRUPÇÃO !!! - TERCEIRA FASE DO CICLO DE INSTRUÇÕES
                for(Interrupts i : irpt) { // verifica se ha interrupcao
                    System.out.println("CPU: Interrupção detectada: " + i);
                }
                if (!irpt.isEmpty()) { // existe interrupção
                    semaCPUWait();
                    ih.handle(irpt); // desvia para rotina de tratamento - esta rotina é do SO
                }
            }
        }
    }
}