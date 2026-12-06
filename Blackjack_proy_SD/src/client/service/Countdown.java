package client.service;

/**
 * Cuenta atrás
 */
public class Countdown implements Runnable {
    private final int seconds;
    private volatile boolean running = true;

    public Countdown(int seconds) {
        this.seconds = seconds;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            for (int left = seconds; left > 0 && running; left--) {
                if (left % 5 == 0 || left <= 3) {
                    System.out.println("... " + left + " s");
                }
                Thread.sleep(1000); // espera un segundo
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
