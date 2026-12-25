public class Stopwatch {
    private long elapsedMillis = 0;
    private long startedAt = 0;
    private boolean running = false;

    public void start() {
        if (!running) {
            startedAt = System.currentTimeMillis();
            running = true;
        }
    }

    public void stop() {
        elapsedMillis = getElapsedMillis();
        running = false;
    }

    public void reset() {
        elapsedMillis = 0;
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public int getSeconds() {
        return (int) (getElapsedMillis() / 1000);
    }

    private long getElapsedMillis() {
        return running ? elapsedMillis + System.currentTimeMillis() - startedAt : elapsedMillis;
    }
}
