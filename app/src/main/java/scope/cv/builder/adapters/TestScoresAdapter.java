package scope.cv.builder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import scope.cv.builder.R;
import scope.cv.builder.SharedData.SharedClass;

public class TestScoresAdapter extends RecyclerView.Adapter<TestScoresAdapter.MyAdapter> {

    Context context;
    private LayoutInflater inflater;

    public TestScoresAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public MyAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (inflater==null){
            inflater= LayoutInflater.from(parent.getContext());
        }
        View view = inflater.inflate(R.layout.test_score_custom, parent, false);
        return new MyAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyAdapter holder, int position) {
        holder.testNameTxt.setText(SharedClass.TestScoreData.get(position).getTestname());
        holder.scoreTxt.setText(SharedClass.TestScoreData.get(position).getScore());
        holder.dateTxt.setText(SharedClass.TestScoreData.get(position).getDate());
        holder.testAuthorityTxt.setText(SharedClass.TestScoreData.get(position).getTestauuthority());
    }

    @Override
    public int getItemCount() {
        return SharedClass.TestScoreData.size();
    }

    public class MyAdapter extends RecyclerView.ViewHolder {
        TextView testNameTxt, scoreTxt, dateTxt, testAuthorityTxt;
        ImageButton deleteBtn;

        public MyAdapter(@NonNull View itemView) {
            super(itemView);

            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            testNameTxt = itemView.findViewById(R.id.testNameTxt);
            scoreTxt = itemView.findViewById(R.id.scoreTxt);
            dateTxt = itemView.findViewById(R.id.dateTxt);
            testAuthorityTxt = itemView.findViewById(R.id.testAuthorityTxt);

            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SharedClass.TestScoreData.remove(getAdapterPosition());
                    notifyDataSetChanged();
                }
            });
        }
    }
}