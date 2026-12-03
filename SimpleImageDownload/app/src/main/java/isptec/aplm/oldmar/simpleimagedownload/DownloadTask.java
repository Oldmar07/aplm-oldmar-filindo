package isptec.aplm.oldmar.simpleimagedownload;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.URL;

// Parâmetros: String (URL) | Void (sem progresso) | Bitmap (resultado)
public class DownloadTask extends AsyncTask<String, Void, Bitmap> {

    private static final String TAG = "DownloadTask";

    // WeakReference: não impede que a Activity seja libertada (evita memory leak)
    private final WeakReference<ImageView> imageViewRef;
    private final WeakReference<TextView> statusTextRef;

    public DownloadTask(ImageView imageView, TextView statusText) {
        this.imageViewRef = new WeakReference<>(imageView);
        this.statusTextRef = new WeakReference<>(statusText);
    }

    // UI thread: antes de começar
    @Override
    protected void onPreExecute() {
        TextView status = statusTextRef.get();
        if (status != null) {
            status.setText(status.getContext().getString(R.string.download_started));
        }
    }

    // Worker thread: tarefa longa (rede). Não toca na UI
    @Override
    protected Bitmap doInBackground(String... inputUrls) {
        try (InputStream in = new URL(inputUrls[0]).openStream()) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            Log.e(TAG, "Erro no download", e);
            return null;
        }
    }

    // UI thread: recebe o valor devolvido por doInBackground
    @Override
    protected void onPostExecute(Bitmap result) {
        ImageView imageView = imageViewRef.get();
        TextView status = statusTextRef.get();
        if (imageView == null || status == null) {
            return; // a Activity já foi destruída
        }
        if (result != null) {
            imageView.setImageBitmap(result);
            status.setText(status.getContext().getString(R.string.download_success));
        } else {
            status.setText(status.getContext().getString(R.string.download_failed));
        }
    }
}