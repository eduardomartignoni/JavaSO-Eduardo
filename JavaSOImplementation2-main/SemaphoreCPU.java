public class SemaphoreCPU {
    private CPU cpu; // referência à CPU
    public SemaphoreCPU(CPU _cpu) {
        cpu = _cpu;
    }
    public void signal() {
        cpu.semaCPUSignal(); // sinaliza que a CPU pode ser executada
    }
}
