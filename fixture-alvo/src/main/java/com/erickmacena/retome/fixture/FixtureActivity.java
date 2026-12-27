package com.erickmacena.retome.fixture;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.TextView;

public class FixtureActivity extends Activity {
    static final String PREFS = "fixture_resultado";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registrar(getIntent());
        renderizar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        registrar(getIntent());
        renderizar();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        registrar(intent);
        renderizar();
    }

    private void registrar(Intent intent) {
        String acao = intent != null ? intent.getAction() : null;
        Uri uri = intent != null ? intent.getData() : null;
        String mime = intent != null ? intent.getType() : null;
        boolean flagLeitura =
                intent != null && (intent.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0;
        boolean leituraConcedida = false;
        if (uri != null) {
            try (Cursor cursor =
                    getContentResolver()
                            .query(uri, new String[] {OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                leituraConcedida = cursor != null;
            } catch (SecurityException erro) {
                leituraConcedida = false;
            }
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit()
                .putString("acao", acao)
                .putString("uri", uri != null ? uri.toString() : null)
                .putString("mime", mime)
                .putBoolean("flagLeitura", flagLeitura)
                .putBoolean("leituraConcedida", leituraConcedida)
                .apply();
    }

    private void renderizar() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String acao = prefs.getString("acao", null);
        String uri = prefs.getString("uri", null);
        String mime = prefs.getString("mime", null);
        boolean leitura = prefs.getBoolean("leituraConcedida", false);
        TextView view = new TextView(this);
        if (uri == null) {
            view.setText(R.string.fixture_app_name);
        } else {
            view.setText(
                    getString(R.string.fixture_app_name)
                            + "\n"
                            + acao
                            + "\n"
                            + uri
                            + "\n"
                            + (mime != null ? mime : "desconhecido")
                            + "\n"
                            + (leitura ? "leitura concedida" : "sem leitura"));
        }
        view.setGravity(Gravity.CENTER);
        view.setTextSize(18);
        setContentView(view);
    }
}
