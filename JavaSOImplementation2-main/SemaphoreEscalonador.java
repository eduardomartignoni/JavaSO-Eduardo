public class SemaphoreEscalonador {
    private Escalonador escalonador; // referência ao escalonador

    public SemaphoreEscalonador(Escalonador _escalonador) {
        this.escalonador = _escalonador;
    }

    public void signal() {
        System.out.println("--Escalonador liberado--");
        escalonador.signalSemaSch(); // sinaliza que o escalonador pode continuar
    }
}