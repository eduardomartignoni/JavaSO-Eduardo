// PUCRS - Escola Politécnica - Sistemas Operacionais
// Prof. Fernando Dotti
// Código fornecido como parte da solução do projeto de Sistemas Operacionais
//
// Estrutura deste código:
//    Todo código está dentro da classe *Sistema*
//    Dentro de Sistema, encontra-se acima a definição de HW:
//           Memory,  Word, 
//           CPU tem Opcodes (codigos de operacoes suportadas na cpu),
//               e Interrupcoes possíveis, define o que executa para cada instrucao
//           VM -  a máquina virtual é uma instanciação de CPU e Memória
//    Depois as definições de SW:
//           no momento são esqueletos (so estrutura) para
//					InterruptHandling    e
//					SysCallHandling 
//    A seguir temos utilitários para usar o sistema
//           carga, início de execução e dump de memória
//    Por último os programas existentes, que podem ser copiados em memória.
//           Isto representa programas armazenados.
//    Veja o main.  Ele instancia o Sistema com os elementos mencionados acima.
//           em seguida solicita a execução de algum programa com  loadAndExec

import Definicoes.Programs;

public class Sistema {
	public HW hw;
	public SO so;
	public Programs progs;


	public Sistema(int tamMemVirtual,int tamMem, int tamPg) {
		progs = new Programs();
		hw = new HW(tamMem);           // memoria do HW tem tamMem palavras
		so = new SO(hw, tamMemVirtual, tamPg, progs);
		hw.cpu.setUtilities(so.utils); // permite cpu fazer dump de memoria ao avancar
	}

	public void run() {
		// so.utils.loadAndExec(progs.retrieveProgram("fatorialV2"));
		Thread shell = new Thread(so.shell);
		Thread escalonador = new Thread(so.escalonador);
		Thread cpu = new Thread(hw.cpu);
		Thread vm = new Thread(so.vm);
		shell.start();
		escalonador.start();
		cpu.start();
		vm.start();
	}
	public static void main(String args[]) {
		Sistema s = new Sistema(1024, 56, 8);
		s.run();
	}
}