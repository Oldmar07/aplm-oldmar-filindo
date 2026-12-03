package isptec.aplm.oldmar.producerconsumerwithlooper;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private Handler handler;

    private class Consumer extends Thread {

        Consumer() {
            super("ConsumerThread");   // [acrescentado] nome para o identificar no ps -T
        }

        @Override
        public void run() {
            Looper.prepare();          // cria Looper + MessageQueue desta thread

            handler = new Handler(Looper.myLooper()) {   // handler ligado ao Looper do Consumer
                @Override
                public void handleMessage(Message msg) {
                    int number = msg.what;
                    String t = " [" + Thread.currentThread().getName() + "]"; // [acrescentado]
                    if (number % 2 == 0) {
                        Log.d("Consumer", number + " is divisible by 2" + t);
                    } else {
                        Log.d("Consumer", number + " is not divisible by 2" + t);
                    }
                }
            };

            Looper.loop();             // ciclo infinito: espera e despacha mensagens
        }
    }

    private class Producer extends Thread {

        public Producer(String name) {
            super(name);
        }

        @Override
        public void run() {
            Random random = new Random();
            while (true) {
                int number = random.nextInt(100);
                Log.d("Producer " + getName(), Integer.toString(number));
                handler.sendEmptyMessage(number);   // coloca na fila do Consumer
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // arranca o consumidor
        new Consumer().start();
        try {
            Thread.sleep(1000);        // dá tempo ao Consumer para criar o handler
        } catch (InterruptedException e) {
        }

        // arranca os produtores
        new Producer("A").start();
        new Producer("B").start();
    }
}