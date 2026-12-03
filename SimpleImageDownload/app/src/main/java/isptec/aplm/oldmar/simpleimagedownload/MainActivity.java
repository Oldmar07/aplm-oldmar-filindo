package isptec.aplm.oldmar.simpleimagedownload;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.net.URL;

public class MainActivity extends AppCompatActivity implements Handler.Callback {

    public static final String KEY_HANDLER_MSG = "status";
    private static final String IMAGE_SOURCE = "https://www.sportsnet.ca/wp-content/uploads/2012/05/madrid_real640-scaled.jpg";

    private Button btnDownloadFile;
    private Button btnDownloadFileAsync;
    private TextView statusTextView;
    private ImageView imageView;

    // (i) Handler associado à UI thread (Looper principal)
    private final Handler handler = new Handler(Looper.getMainLooper(), this);

    private Runnable imageDownloader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnDownloadFile = findViewById(R.id.btnDownloadFile);
        btnDownloadFileAsync = findViewById(R.id.btnDownloadFileAsync);
        imageView = findViewById(R.id.image_view);
        statusTextView = findViewById(R.id.status);

        imageDownloader = new Runnable() {
            @Override
            public void run() {
                downloadImage(IMAGE_SOURCE);
            }
        };

        btnDownloadFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new Thread(imageDownloader, "Download thread").start();
                statusTextView.setText(getString(R.string.download_started));
            }
        });

        // Exercício I.3 (AsyncTask) - a implementar no passo seguinte
        btnDownloadFileAsync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // um AsyncTask só executa uma vez: cria-se uma instância nova por clique
                new DownloadTask(imageView, statusTextView).execute(IMAGE_SOURCE);
            }
        });
    }

    // (ii) Callback executado SEMPRE na UI thread
    @Override
    public boolean handleMessage(Message msg) {
        Bundle data = msg.getData();
        String status = data.getString(KEY_HANDLER_MSG);
        statusTextView.setText(status);
        return true; // mensagem tratada
    }

    // (iii) Chamado pela worker thread para enviar texto à UI thread
    private void sendMessage(String text) {
        Message msg = handler.obtainMessage();
        Bundle data = new Bundle();
        data.putString(KEY_HANDLER_MSG, text);
        msg.setData(data);
        handler.sendMessage(msg);
    }

    private void downloadImage(String urlStr) {
        try {
            URL imageUrl = new URL(urlStr);
            Bitmap image = BitmapFactory.decodeStream(imageUrl.openStream());
            if (image != null) {
                sendMessage(getString(R.string.download_success));
            } else {
                sendMessage(getString(R.string.download_failed_stream));
            }
        } catch (Exception e) {
            sendMessage(getString(R.string.download_failed));
            Log.e("DL", "Erro no download", e);
        }
    }
}