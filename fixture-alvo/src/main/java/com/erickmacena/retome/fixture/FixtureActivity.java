package com.erickmacena.retome.fixture;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

public class FixtureActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView view = new TextView(this);
        view.setText(R.string.fixture_app_name);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(24);
        setContentView(view);
    }
}
