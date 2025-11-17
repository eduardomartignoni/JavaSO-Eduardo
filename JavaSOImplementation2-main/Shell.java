import java.util.Scanner;

// Conhece thread console e GP
// Apenas a main conhece ele

public class Shell implements Runnable{

    private GerenteProcessos gerenteProcessos;
    private Console console;
    private Utilities utilities;
    private boolean usingInput = true;

    public Shell(GerenteProcessos gerenteProcessos, Console console, Utilities utilities) {
        this.utilities = utilities;
        this.console = console;
        this.gerenteProcessos = gerenteProcessos;
    }

    @Override
    public void run() {
        while (true) {
            if(usingInput){
                int option = showOptions();
                handleOptions(option);      
            }    
        }
    }
    
    public int showOptions() {
        System.out.println("0 = newProgram   -  1 = ps  - 2 = dump - 3 = dumpMem - 4 = toggleTrace - 5 = trocar pro console - 6 = sair");
        Scanner scanner = new Scanner(System.in);
        return scanner.nextInt();
    }

    public void handleOptions(int option){
        switch (option){
            case 0:
                utilities.newProgram();
                break;
            case 1:
                utilities.ps();
                break;
            case 2:
                Scanner scanner2 = new Scanner(System.in);
                int pid = scanner2.nextInt();
                utilities.dumpProcess(pid);
                break;
            case 3:
                Scanner scanner3 = new Scanner(System.in);
                int start = scanner3.nextInt();
                int end = scanner3.nextInt();
                utilities.dump(start, end);
                break;
            case 4:
                utilities.toggleTrace();
                break;
            case 5:
                System.out.println("Trocando para console...");
                usingInput = false;
                console.mostrarIO();
                usingInput = true;
                break;
            case 6:
                System.out.println("Saindo...");
                System.exit(0);
                break;
            case 7:
                System.out.println("Mostrando respostas do console:");
                console.mostraRespostas();
                break;
            case 8:
                System.out.println("Dump da VM:");
                Scanner scanner4 = new Scanner(System.in);
                int start1 = scanner4.nextInt();
                int end1 = scanner4.nextInt();
                utilities.dumpVM(start1, end1);
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }
}
