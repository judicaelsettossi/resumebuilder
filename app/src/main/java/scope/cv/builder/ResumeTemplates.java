package scope.cv.builder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.ButterKnife;
import scope.cv.builder.SharedData.SharedClass;

public class ResumeTemplates extends AppCompatActivity {

    TemplateAdapter templateAdapter;
    @BindView(R.id.resumeTemplatesRV)
    RecyclerView resumeTemplatesRV;

    Integer[] templates = {R.drawable.seven, R.drawable.eight, R.drawable.nine, R.drawable.ten, R.drawable.eleven, R.drawable.twelve,
            R.drawable.one, R.drawable.two, R.drawable.three, R.drawable.four, R.drawable.five, R.drawable.six};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resume_templates);
        ButterKnife.bind(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        resumeTemplatesRV.setLayoutManager(new GridLayoutManager(this, 2));
        templateAdapter = new TemplateAdapter();
        resumeTemplatesRV.setAdapter(templateAdapter);

    }

    private class TemplateAdapter extends RecyclerView.Adapter<TemplateAdapter.MyAdapter> {

        private LayoutInflater inflater;

        @NonNull
        @Override
        public MyAdapter onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            if (inflater == null) {
                inflater = LayoutInflater.from(viewGroup.getContext());
            }
            View view = inflater.inflate(R.layout.resume_template_custom, viewGroup, false);
            return new MyAdapter(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyAdapter myAdapter, int i) {
            myAdapter.templateimg.setImageResource(templates[i]);
        }

        @Override
        public int getItemCount() {
            return templates.length;
        }

        public class MyAdapter extends RecyclerView.ViewHolder {
            ImageView templateimg;

            public MyAdapter(@NonNull View itemView) {
                super(itemView);

                templateimg = itemView.findViewById(R.id.templateimg);
                itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        SharedClass.template_no = getAdapterPosition();
                        startActivity(new Intent(ResumeTemplates.this, MainActivity.class));
                    }
                });
            }
        }
    }

}
