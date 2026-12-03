package isptec.aplm.oldmar.threadcounter;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ThreadCounter";
    private Thread worker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnStart = findViewById(R.id.btnStart);
        Button btnStop = findViewById(R.id.btnStop);

        btnStart.setOnClickListener(v -> startCounting());
        btnStop.setOnClickListener(v -> stopCounting());
    }

    private void startCounting() {
        stopCounting();                       // evita duas threads em simultâneo
        worker = new Thread(new CounterTask(), "CounterThread");
        worker.start();                       // nova tarefa => contador volta a 0
    }

    private void stopCounting() {
        if (worker != null) {
            worker.interrupt();               // pede à worker thread para terminar
            worker = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopCounting();                       // não deixar a thread órfã
    }

    private static class CounterTask implements Runnable {
        @Override
        public void run() {
            int counter = 0;
            while (!Thread.currentThread().isInterrupted()) {
                Log.d(TAG, "tick " + counter);
                counter++;
                try {
                    Thread.sleep(1000);       // bloqueia 1 segundo
                } catch (InterruptedException e) {
                    Log.d(TAG, "interrompida, a terminar");
                    return;                   // sai do ciclo da worker thread
                }
            }
        }
    }
}