package com.erickmacena.retome.fixture;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

public class FixtureResultadoProvider extends ContentProvider {
    private static final String[] COLUNAS = {
        "acao", "uri", "mime", "flagLeitura", "leituraConcedida"
    };

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder) {
        SharedPreferences prefs =
                getContext().getSharedPreferences(FixtureActivity.PREFS, Context.MODE_PRIVATE);
        MatrixCursor cursor = new MatrixCursor(COLUNAS);
        cursor.addRow(
                new Object[] {
                    prefs.getString("acao", null),
                    prefs.getString("uri", null),
                    prefs.getString("mime", null),
                    prefs.getBoolean("flagLeitura", false) ? 1 : 0,
                    prefs.getBoolean("leituraConcedida", false) ? 1 : 0
                });
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SharedPreferences prefs =
                getContext().getSharedPreferences(FixtureActivity.PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        return 1;
    }
}
