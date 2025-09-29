package scope.cv.builder;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import scope.cv.builder.SharedData.SharedClass;

public class ViewCVContent extends AppCompatActivity {

    ImageView img;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_cvcontent);

        Spanned htmlAsSpanned = Html.fromHtml(SharedClass.htmlContent.toString());
        textView = (TextView) findViewById(R.id.textView);
        textView.setText(htmlAsSpanned);

        textView.buildDrawingCache();
        img = (ImageView)findViewById(R.id.imageview);

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                img.setImageBitmap(convertViewToBitmap(textView));
                //Do something after 100ms
            }
        }, 100);

    }

    public static Bitmap convertViewToBitmap(View view)
    {
        view.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        );
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        Bitmap bitmap = view.getDrawingCache();

        return bitmap;
    }

}
