import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class Async {
    private Async() {}

    public static <T> void run(Callable<T> job, Consumer<T> onSuccess, Consumer<Exception> onError) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return job.call(); }

            @Override protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    Throwable c = e.getCause();
                    onError.accept(c instanceof Exception ? (Exception) c : e);
                } catch (InterruptedException e) {
                    onError.accept(e);
                }
            }
        }.execute();
    }
}
