package scope.cv.builder;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class MainOptionsActivity extends AppCompatActivity {

    @BindView(R.id.btnGenerateResume)
    CardView btnGenerateResume;
    @BindView(R.id.btnGenerateCover)
    CardView btnGenerateCover;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_options);
        ButterKnife.bind(this);

        Dexter.withActivity(this)
                .withPermissions(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                ).withListener(new MultiplePermissionsListener() {
            @Override public void onPermissionsChecked(MultiplePermissionsReport report) {/* ... */}
            @Override public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {/* ... */}
        }).check();

    }

    @OnClick({R.id.btnGenerateResume, R.id.btnGenerateCover})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnGenerateResume:
                startActivity(new Intent(getApplicationContext(), ResumeTemplates.class));
                break;
            case R.id.btnGenerateCover:
                startActivity(new Intent(getApplicationContext(), CoverTemplates.class));
                break;
        }
    }
}
