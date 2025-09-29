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

public class PublicationsAdapter extends RecyclerView.Adapter<PublicationsAdapter.MyAdapter> {

    Context context;
    private LayoutInflater inflater;

    public PublicationsAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public MyAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (inflater==null){
            inflater= LayoutInflater.from(parent.getContext());
        }
        View view = inflater.inflate(R.layout.publications_custom, parent, false);
        return new MyAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyAdapter holder, int position) {
        holder.publisherTxt.setText(SharedClass.PublicationsData.get(position).getPublisher());
        holder.yearTxt.setText(SharedClass.PublicationsData.get(position).getYear());
        holder.titleTxt.setText(SharedClass.PublicationsData.get(position).getTitle());
        holder.JournalTxt.setText(SharedClass.PublicationsData.get(position).getJournal());
        holder.descriptionTxt.setText(SharedClass.PublicationsData.get(position).getDescription());
    }

    @Override
    public int getItemCount() {
        return SharedClass.PublicationsData.size();
    }

    public class MyAdapter extends RecyclerView.ViewHolder {
        TextView publisherTxt, yearTxt, titleTxt, JournalTxt, descriptionTxt;
        ImageButton deleteBtn;

        public MyAdapter(@NonNull View itemView) {
            super(itemView);

            publisherTxt = itemView.findViewById(R.id.publisherTxt);
            yearTxt = itemView.findViewById(R.id.yearTxt);
            titleTxt = itemView.findViewById(R.id.titleTxt);
            JournalTxt = itemView.findViewById(R.id.JournalTxt);
            descriptionTxt = itemView.findViewById(R.id.descriptionTxt);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);

            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SharedClass.PublicationsData.remove(getAdapterPosition());
                    notifyDataSetChanged();
                }
            });
        }
    }
}