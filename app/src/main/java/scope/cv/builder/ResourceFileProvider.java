package scope.cv.builder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ShareCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ResourceFileProvider {

    private static final String TAG = "ResourceFileProvider";
    public static final String FOLDER_RAW = "raw";
    public static final String TYPE_IMAGE = "image/*";

    private final Activity activity;
    private final String directory;
    private final String fileName;
    private final String fileExtension;
    private final String fileType;

    private ResourceFileProvider(@NonNull Activity activity, @NonNull String directory, @NonNull String fileName, @NonNull String fileExtension, @NonNull String fileType) {
        this.activity = activity;
        this.directory = directory;
        this.fileName = fileName;
        this.fileExtension = fileExtension;
        this.fileType = fileType;
    }

    private void prepareAndShare(InputStream inputStream) {
        try {
            byte[] buff = new byte[1024];
            int len;
            FileOutputStream outputStream = activity.openFileOutput(fileName.concat(".").concat(fileExtension), Context.MODE_PRIVATE);
            if (inputStream != null) {
                while ((len = inputStream.read(buff)) > 0) {
                    outputStream.write(buff, 0, len);
                }
                inputStream.close();
            }
            outputStream.close();
        } catch (IOException e) {
            Log.e(TAG, e.getLocalizedMessage());
        }

        Uri uri = FileProvider.getUriForFile(activity, activity.getResources().getString(R.string.rfp_provider_authority), new File(activity.getFilesDir(), fileName.concat(".").concat(fileExtension)));

        Intent intent = ShareCompat.IntentBuilder.from(activity).getIntent();
        intent.setAction(Intent.ACTION_SEND);
        intent.setType(fileType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        if (intent.resolveActivity(activity.getPackageManager()) != null) {
            activity.startActivity(intent);
        }
    }

    private boolean isValidResId(int resId) {
        return resId != 0;
    }

    public static class Builder {
        private final Activity activity;
        private String directory;
        private String fileName;
        private String fileExtension;
        private String fileType;

        private Builder(Activity activity) {
            this.activity = activity;
        }

        /**
         * @param activity a valid Activity used as Context and to start the "share" Intent
         * @return the Builder itself.
         */
        public static Builder from(@NonNull Activity activity) {
            return new Builder(activity);
        }


    }


}