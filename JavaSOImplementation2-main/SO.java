import Definicoes.Programs;

public class SO {
    public Shell shell;
    public Console console;
    public GerenteMemoria gm;
    public GerenteProcessos gp;
    public InterruptHandling ih;
    public SysCallHandling sc;
    public Utilities utils;
    public Escalonador escalonador;
    public SemaphoreEscalonador semaphoreEscalonador;
    public SemaphoreCPU semaphoreCPU;
    public VM vm;

    public SO(HW hw, int tamVm, int tamPg, Programs progs) {
        semaphoreCPU = new SemaphoreCPU(hw.cpu);
        escalonador = new Escalonador(semaphoreCPU, hw.cpu);
        semaphoreEscalonador = new SemaphoreEscalonador(escalonador);
        gm = new GerenteMemoria(tamVm, hw.mem.pos.length, tamPg);
        gp = new GerenteProcessos(gm, hw.mem.pos, semaphoreEscalonador);
        vm = new VM(tamVm, gp, hw.cpu);
        gp.setVM(vm.mem);
        ih = new InterruptHandling(hw, gp, semaphoreEscalonador); // rotinas de tratamento de int
        utils = new Utilities(hw, progs, gp, vm);
        console = new Console(hw.cpu, hw.mem.pos, vm.mem);
        shell = new Shell(gp, console, utils);
        sc = new SysCallHandling(hw, semaphoreEscalonador, console); // chamadas de sistema
        hw.cpu.setAddressOfHandlers(ih, sc);
    }
}