public class Context {
    private int pc;
    private int[] registers;
    public Context(int pc, int[] registers){
        this.pc = pc;
        this.registers = registers;
    }
    public int getPc() {
        return pc;
    }
    public void setPc(int pc) {
        this.pc = pc;
    }
    public int[] getRegisters() {
        return registers;
    }
    public void setRegisters(int[] registers) {
        this.registers = registers;
    }
}
