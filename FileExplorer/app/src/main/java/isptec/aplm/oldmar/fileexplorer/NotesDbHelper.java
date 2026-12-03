package isptec.aplm.oldmar.fileexplorer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class NotesDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;

    public NotesDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE notes ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "text TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS notes");
        onCreate(db);
    }

    public long insertNote(String text) {
        ContentValues values = new ContentValues();
        values.put("text", text);
        return getWritableDatabase().insert("notes", null, values);
    }

    public List<String> getAllNotes() {
        List<String> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("notes",
                new String[]{"_id", "text"}, null, null, null, null, "_id ASC")) {
            while (c.moveToNext()) {
                list.add(c.getLong(0) + ": " + c.getString(1));
            }
        }
        return list;
    }
}