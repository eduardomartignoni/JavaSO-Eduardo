public class RunningProcessContainer {
    private static final Object object = new Object();
    private static volatile RunningProcessContainer instance = null;

    private static ProcessControlBlock runningProcess = null;
    private RunningProcessContainer() {
    }
    public static RunningProcessContainer getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (object) {
            if (instance == null) {
                instance = new RunningProcessContainer();
            }
            return instance;
        }
    }
    public ProcessControlBlock getRunningProcess() {
        return runningProcess;
    }
    public void setRunningProcess(ProcessControlBlock pcb) {
        runningProcess = pcb;
    }
    public boolean isRunningProcessNull() {
        return runningProcess == null;
    }
    public void removeRunningProcess() {
        runningProcess = null;
    }
}