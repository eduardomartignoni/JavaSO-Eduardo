import java.util.List;

import Definicoes.Word;

public class ProcessControlBlock{
    private int id;
    private List<Pagina> tabelaPaginas;
    private Word[] program;
    private Context context;
    private Status status;

    public ProcessControlBlock(int id, List<Pagina> tabelaPaginas, Word[] program){
        this.id = id;
        this.tabelaPaginas = tabelaPaginas;
        this.program = program;
        this.context = new Context(0, new int[10]); // Cria contexto com pc = 0, e 10 registradores zerados
        this.status = Status.READY;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Pagina> getTabelaPaginas() {
        return tabelaPaginas;
    }

    public void setTabelaPaginas(List<Pagina> tabelaPaginas) {
        this.tabelaPaginas = tabelaPaginas;
    }

    public Word[] getProgram() {
        return program;
    }

    public void setProgram(Word[] program) {
        this.program = program;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void printProcess() {
        System.out.println("Process ID: " + id);
        System.out.println("Status: " + status);
        System.out.println("Context: PC = " + context.getPc() + ", Registers = " + java.util.Arrays.toString(context.getRegisters()));
        System.out.println();
    }
}