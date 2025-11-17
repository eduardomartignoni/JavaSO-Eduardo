import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import Definicoes.Opcode;
import Definicoes.Word;

public class Console implements Runnable{

    private ContainerFilaPedidosConsole filaPedidosConsole;
    private CPU cpu;
    private Word[] mem;
    private Word[] vm;
    private List<Integer> respostas;

    @Override
    public void run() {
        
    }

    public Console(CPU _cpu, Word[] _mem, Word[] _vm) {
        this.vm = _vm;
        filaPedidosConsole = ContainerFilaPedidosConsole.getInstance();
        cpu = _cpu;
        mem = _mem;
        respostas = new ArrayList<>();
    }

    public void mostrarIO(){
        PedidoIO proc = filaPedidosConsole.getPedidoFromFilaPedidosConsole();
        int pid = proc.getIdProcesso();
        
        System.out.println("Processo " + pid + " está aguardando entrada/saída.");
        System.out.print("Digite o valor de retorno para o processo " + pid + ": ");
        Scanner scanner = new Scanner(System.in);
        int resp = scanner.nextInt();
        scanner.nextLine(); // Limpa o buffer do scanner
        responderIO(resp, proc);
        cpu.addIntRetIO(pid);
    }

    public void responderIO(int resp, PedidoIO proc){
        if(proc.getPosicaoMemoria() > 0){
            mem[proc.getPosicaoMemoria()] = new Word(Opcode.DATA, resp, resp, resp); // escreve o valor na memória
        }
        vm[proc.getPosicaoMemoria()] = new Word(Opcode.DATA, resp, resp, resp); // escreve o valor na memória virtual
        System.out.println("Valor " + resp + " escrito na memória na posição " + proc.getPosicaoMemoria() + " para o processo " + proc.getIdProcesso() + ".");
        cpu.addIntRetIO(proc.getIdProcesso()); // adiciona o processo ao retorno de IO
    }

    // OS METODOS DEBAIXO SAO APENAS PARA DEBUG

    public void addResposta(int resposta) {
        respostas.add(resposta);
    }

    public void mostraRespostas(){
        respostas.forEach(resposta -> {
            System.out.println("Resposta: " + resposta);
        });
    }
}
