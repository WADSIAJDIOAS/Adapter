package com.wadsiajdioas.healthmate.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.wadsiajdioas.healthmate.model.HealthRecord;

import java.util.ArrayList;
import java.util.List;

/** 健康记录数据库：使用原生 SQLiteOpenHelper，零第三方依赖。 */
public class HealthDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "healthmate.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_RECORDS = "records";
    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_VALUE = "value";
    public static final String COL_NOTE = "note";
    public static final String COL_TIME = "timestamp";

    public HealthDatabase(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_RECORDS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_VALUE + " REAL NOT NULL, "
                + COL_NOTE + " TEXT, "
                + COL_TIME + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    public long insert(HealthRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, record.getType());
        values.put(COL_VALUE, record.getValue());
        values.put(COL_NOTE, record.getNote() == null ? "" : record.getNote());
        values.put(COL_TIME, record.getTimestamp());
        return db.insert(TABLE_RECORDS, null, values);
    }

    public int delete(long id) {
        return getWritableDatabase().delete(TABLE_RECORDS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void clearAll() {
        getWritableDatabase().delete(TABLE_RECORDS, null, null);
    }

    public List<HealthRecord> getAll() {
        List<HealthRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_RECORDS, null, null, null, null, null, COL_TIME + " DESC");
        try {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    /** 查询某天的记录（本地时区，按年月日边界）。 */
    public List<HealthRecord> getByDay(long dayStart, long dayEnd) {
        List<HealthRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String where = COL_TIME + ">=? AND " + COL_TIME + "<?";
        String[] args = new String[]{String.valueOf(dayStart), String.valueOf(dayEnd)};
        Cursor c = db.query(TABLE_RECORDS, null, where, args, null, null, COL_TIME + " DESC");
        try {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    /** 某天某类型的合计值。 */
    public float sumByTypeAndDay(String type, long dayStart, long dayEnd) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT SUM(" + COL_VALUE + ") FROM " + TABLE_RECORDS
                + " WHERE " + COL_TYPE + "=? AND " + COL_TIME + ">=? AND " + COL_TIME + "<?";
        String[] args = new String[]{type, String.valueOf(dayStart), String.valueOf(dayEnd)};
        Cursor c = db.rawQuery(sql, args);
        try {
            if (c.moveToFirst() && !c.isNull(0)) return c.getFloat(0);
        } finally {
            c.close();
        }
        return 0f;
    }

    /** 某天某类型的记录条数。 */
    public int countByTypeAndDay(String type, long dayStart, long dayEnd) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + TABLE_RECORDS
                + " WHERE " + COL_TYPE + "=? AND " + COL_TIME + ">=? AND " + COL_TIME + "<?";
        String[] args = new String[]{type, String.valueOf(dayStart), String.valueOf(dayEnd)};
        Cursor c = db.rawQuery(sql, args);
        try {
            if (c.moveToFirst()) return c.getInt(0);
        } finally {
            c.close();
        }
        return 0;
    }

    /** 全部记录中某类型的累计值。 */
    public float totalByType(String type) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_VALUE + ") FROM " + TABLE_RECORDS
                + " WHERE " + COL_TYPE + "=?", new String[]{type});
        try {
            if (c.moveToFirst() && !c.isNull(0)) return c.getFloat(0);
        } finally {
            c.close();
        }
        return 0f;
    }

    private HealthRecord fromCursor(Cursor c) {
        HealthRecord r = new HealthRecord();
        r.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        r.setType(c.getString(c.getColumnIndexOrThrow(COL_TYPE)));
        r.setValue(c.getFloat(c.getColumnIndexOrThrow(COL_VALUE)));
        r.setNote(c.getString(c.getColumnIndexOrThrow(COL_NOTE)));
        r.setTimestamp(c.getLong(c.getColumnIndexOrThrow(COL_TIME)));
        return r;
    }
}
