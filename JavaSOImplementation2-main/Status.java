public enum Status {
    READY, BLOCKED, RUNNING, FINISHED;
    // FINISHED should not exist but is here for debugging purposes as debug mode allows a process to finish
    // without being killed by the OS, so it is necessary to have a status to indicate
    // that the process has finished its execution.
}
