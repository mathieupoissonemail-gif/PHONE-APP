package nz.phoneapp;

final class UpdateTransfer {
    enum Choice { PATCH, RETRY, FULL, CANCEL }
    private Choice choice = Choice.PATCH;
    long patchBytes, fullBytes;
    int retries, base;
    String reason = "none";
    final long started = System.nanoTime();

    boolean choose(Choice next) {
        if (choice == Choice.CANCEL || choice == Choice.FULL) return false;
        if (next == Choice.RETRY) retries++;
        choice = next;
        return next != Choice.CANCEL;
    }

    boolean full() { return choice == Choice.FULL; }

    String summary() {
        return "base=" + base + " patchBytes=" + patchBytes + " fullBytes=" + fullBytes
            + " retries=" + retries + " choice=" + choice + " reason=" + reason
            + " elapsedMs=" + (System.nanoTime()-started)/1000000;
    }
}
