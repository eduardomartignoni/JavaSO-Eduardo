// Nao conhece nada
// Conhecido pelo GP

// Desaloca memoria: DONE
// Paginacao: DONE? TODO: Test

import java.util.ArrayList;
import java.util.List;

public class GerenteMemoria {
    private static int tamPags;
    private int tamMem;
    private int fifoCounter = 1; // Usando counter para array virar fila (guardo o head da fila) -> preserva nop também
    private boolean[] pagDisponiveisVM;
    private boolean[] pagDisponiveisPrimaria;
    public GerenteMemoria(int tamMemVM, int tamMemPrimaria, int tamPg){
        tamMem = tamMemPrimaria;
        tamPags = tamPg;
        int numPagVM = tamMemVM/tamPg;
        int numPagPrimaria = tamMemPrimaria/tamPg;
        System.out.println("Gerente de Memória criado com " + numPagVM + " páginas de memória virtual e " + numPagPrimaria + " páginas de memória primária.");
        pagDisponiveisVM = new boolean[numPagVM];
        pagDisponiveisPrimaria = new boolean[numPagPrimaria];
        for(int i = 0; i < numPagVM; i++){
            pagDisponiveisVM[i] = true;
        }
        for(int i = 0; i < numPagPrimaria; i++){
            pagDisponiveisPrimaria[i] = true;
        }
        pagDisponiveisPrimaria[0] = false; // primeira pagina é reservada para o NOP
    }
    public boolean[] getpagDisponiveisVM() {
        return pagDisponiveisVM;
    }
    public boolean[] getpagDisponiveisPrimaria() {
        return pagDisponiveisPrimaria;
    }
    // Null if cant
    // Else tabela pagina
    public List<Pagina> aloca(int nroPalavras){
        //Boolean aloca(IN int nroPalavras, OUT tabelaPaginas []int)
        // retorna true se consegue alocar ou falso caso negativo
        // cada posição i do vetor de saída “tabelaPaginas” informa em que frame a página i deve ser hospedada
        int pagAchadas = 0;
        int index = 0;
        int numPags = (int)Math.ceil(nroPalavras/(double)tamPags);
        List<Pagina> tabelaPaginas = new ArrayList<>();
        while(pagAchadas < numPags && index <= pagDisponiveisVM.length){
            if(pagDisponiveisVM[index]){
                tabelaPaginas.add(new Pagina(-1, index));
                pagAchadas++;
            }
            index++;
        }
        if(pagAchadas == numPags){
            for(int i = 0; i < pagAchadas; i++){
                pagDisponiveisVM[tabelaPaginas.get(i).getIndexVM()] = false;
            }
            tabelaPaginas.get(0).setIndexPrimaria(requestPaginaMemoriaPrimaria());
            return tabelaPaginas;
        }
        return null;
    }

    public void desaloca(List<Pagina> tabelaPaginas){
        // simplesmente libera os frames alocados
        for(int i = 0; i < tabelaPaginas.size(); i++){
            int index = tabelaPaginas.get(i).getIndexVM();
            if(index != -1) {
                System.out.println("Liberando página no frame " + index);
                pagDisponiveisVM[index] = true;
            }
        }
    }

    public static int translate(int processCounter, List<Pagina> tabelaPaginas){
        int processPage = processCounter/tamPags;
        int offset = processCounter%tamPags;
        int programPage = tabelaPaginas.get(processPage).getIndexPrimaria();
        if(programPage == -1){ // Page fault
            System.out.println("Erro: Página não alocada no processo. PC: " + processCounter);
            return -1;
        }
        int programCounter = programPage*tamPags + offset;
        return programCounter;
    }

    public static int translateVM(int processCounter, List<Pagina> tabelaPaginas){
        int processPage = processCounter/tamPags;
        int offset = processCounter%tamPags;
        int programPage = tabelaPaginas.get(processPage).getIndexVM();
        return programPage * tamPags + offset; // Retorna o endereço virtual
    }

    public int requestPaginaMemoriaPrimaria() {
        for(int i = 0; i < tamMem/tamPags; i++) {
            if(pagDisponiveisPrimaria[i]) {
                pagDisponiveisPrimaria[i] = false; // Marca a página como alocada
                System.out.println("Frame livre alocado - " + i);
                return i; // Retorna o índice da página alocada
            }
        }
        System.out.println("PageFaultHandle: Nenhum frame livre encontrado, vitimizando página usando FIFO.");
        int pageToReplace = fifoCounter; // Pega a página a ser substituída
        System.out.println("PageFaultHandle: Página vitimizada - " + pageToReplace);
        increaseFifoCounter();
        return pageToReplace;
    }

    public int getTamPags() {
        return tamPags;
    }
    public int getNumPaginas() {
        return pagDisponiveisVM.length;
    }

    private void increaseFifoCounter() {
        fifoCounter++;
        if (fifoCounter >= pagDisponiveisPrimaria.length) {
            fifoCounter = 1; // Reseta o contador se ultrapassar o tamanho do array
        }
    }
}
