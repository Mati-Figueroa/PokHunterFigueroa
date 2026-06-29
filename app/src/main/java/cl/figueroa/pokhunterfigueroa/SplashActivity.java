package cl.figueroa.pokhunterfigueroa;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (NetworkUtil.isConnected(this)) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            } else {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.sin_internet)
                        .setMessage(R.string.sin_internet_msg)
                        .setPositiveButton("Salir", (dialog, which) -> finish())
                        .setCancelable(false)
                        .show();
            }
        }, 2000);
    }
}
