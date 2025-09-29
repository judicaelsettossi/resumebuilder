package scope.cv.builder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.SharedData.SharedClass;

public class SplashActivity extends AppCompatActivity {

    int flag = 0;
    SharedPreferences preferences;
    DBManager dbManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        setContentView(R.layout.activity_splash);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getPreferences();

        dbManager = new DBManager(this);
        dbManager.open();
        try {
            if (flag == 0) {
                dbManager.copyDataBase();
                flag = 1;
                editPreferences();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        startActivityMainDelay();
    }

    // Delay for SplashScreen
    private void startActivityMainDelay() {
        TimerTask task = new TimerTask() {
            @Override
            public void run() {

                SharedClass.email = "user@gmail.com";
                SharedClass.status = 2;
                startActivity(new Intent(getApplicationContext(), MainOptionsActivity.class));
                finish();
            }
        };
        new Timer().schedule(task, 3000);
    }

    public void editPreferences() {
        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("flag", flag);
        editor.apply();
        editor.commit();
    }

    public void getPreferences() {
        preferences = PreferenceManager.getDefaultSharedPreferences(this);
        flag = preferences.getInt("flag", 0);
    }

}
