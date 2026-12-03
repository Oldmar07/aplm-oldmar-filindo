package isptec.aplm.oldmar.fileexplorer;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class PrefsDbActivity extends Activity {

    private static final String PREFS = "lab04_prefs";
    private static final String KEY_LAUNCHES = "launches";
    private static final String KEY_LAST_TEXT = "last_text";

    private EditText input;
    private TextView output;
    private NotesDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setFitsSystemWindows(true);

        input = new EditText(this);
        input.setHint("Texto");
        Button btnPrefs = new Button(this);
        btnPrefs.setText("Guardar em SharedPreferences");
        Button btnDb = new Button(this);
        btnDb.setText("Adicionar nota (SQLite)");
        output = new TextView(this);

        root.addView(input);
        root.addView(btnPrefs);
        root.addView(btnDb);
        root.addView(output);
        setContentView(root);

        db = new NotesDbHelper(this);

        // contador de aberturas da actividade
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit().putInt(KEY_LAUNCHES, prefs.getInt(KEY_LAUNCHES, 0) + 1).apply();

        btnPrefs.setOnClickListener(v -> {
            prefs.edit().putString(KEY_LAST_TEXT, input.getText().toString()).apply();
            show();
        });

        btnDb.setOnClickListener(v -> {
            final String text = input.getText().toString();
            new Thread(() -> {                       // E/S fora da UI thread
                db.insertNote(text);
                runOnUiThread(this::show);
            }, "DbInsertThread").start();
        });

        show();
    }

    private void show() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        final String header = "SharedPreferences: launches="
                + prefs.getInt(KEY_LAUNCHES, 0)
                + ", last_text=" + prefs.getString(KEY_LAST_TEXT, "(vazio)")
                + "\n\nSQLite (notes):\n";
        new Thread(() -> {
            final List<String> notes = db.getAllNotes();
            runOnUiThread(() -> output.setText(header
                    + (notes.isEmpty() ? "(sem notas)" : TextUtils.join("\n", notes))));
        }, "DbReadThread").start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}