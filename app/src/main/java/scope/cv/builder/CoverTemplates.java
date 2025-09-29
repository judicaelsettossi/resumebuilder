package scope.cv.builder;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.ButterKnife;
import scope.cv.builder.SharedData.SharedClass;

public class CoverTemplates extends AppCompatActivity {

    TemplateAdapter templateAdapter;
    @BindView(R.id.resumeTemplatesRV)
    RecyclerView resumeTemplatesRV;

    Integer[] templates = {R.drawable.coverone, R.drawable.covertwo, R.drawable.coverthree, R.drawable.coverfour, R.drawable.coverfive};
    String[] titles = {"Fresher Cover Letter", "HR Cover Letter", "Banking Cover Letter", "Accountant Cover Letter", "Fashion Designing Cover"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cover_templates);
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
            myAdapter.subNameTxt.setText(titles[i]);
        }

        @Override
        public int getItemCount() {
            return templates.length;
        }

        public class MyAdapter extends RecyclerView.ViewHolder {
            ImageView templateimg;
            TextView subNameTxt;

            public MyAdapter(@NonNull View itemView) {
                super(itemView);

                subNameTxt = itemView.findViewById(R.id.subNameTxt);
                templateimg = itemView.findViewById(R.id.templateimg);
                itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        SharedClass.template_no = getAdapterPosition();
                        startActivity(new Intent(CoverTemplates.this, CoverLetterTempelateOne.class));
                    }
                });
            }
        }
    }

}
