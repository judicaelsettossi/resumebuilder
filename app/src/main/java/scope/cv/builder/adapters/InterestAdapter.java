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

public class InterestAdapter extends RecyclerView.Adapter<InterestAdapter.MyAdapter> {

    Context context;
    private LayoutInflater inflater;

    public InterestAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public MyAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (inflater==null){
            inflater= LayoutInflater.from(parent.getContext());
        }
        View view = inflater.inflate(R.layout.interest_custom, parent, false);
        return new MyAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyAdapter holder, int position) {
        holder.proficiencyTxt.setText(SharedClass.interestsData.get(position));
    }

    @Override
    public int getItemCount() {
        return SharedClass.interestsData.size();
    }

    public class MyAdapter extends RecyclerView.ViewHolder {
        TextView proficiencyTxt;
        ImageButton deleteBtn;

        public MyAdapter(@NonNull View itemView) {
            super(itemView);

            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            proficiencyTxt = itemView.findViewById(R.id.proficiencyTxt);

            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SharedClass.interestsData.remove(getAdapterPosition());
                    notifyDataSetChanged();
                }
            });
        }
    }
}