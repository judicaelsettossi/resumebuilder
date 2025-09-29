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

public class CertificationsAdapter extends RecyclerView.Adapter<CertificationsAdapter.MyAdapter> {

    Context context;
    private LayoutInflater inflater;

    public CertificationsAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public MyAdapter onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (inflater==null){
            inflater= LayoutInflater.from(parent.getContext());
        }
        View view = inflater.inflate(R.layout.certifications_custom, parent, false);
        return new MyAdapter(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyAdapter holder, int position) {
        holder.titleTxt.setText(SharedClass.CertificationsData.get(position).getTitle());
        holder.durationTxt.setText(SharedClass.CertificationsData.get(position).getYear());
        holder.organizationTxt.setText(SharedClass.CertificationsData.get(position).getOrganization());
    }

    @Override
    public int getItemCount() {
        return SharedClass.CertificationsData.size();
    }

    public class MyAdapter extends RecyclerView.ViewHolder {
        TextView titleTxt, durationTxt, organizationTxt;
        ImageButton deleteBtn;

        public MyAdapter(@NonNull View itemView) {
            super(itemView);

            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            titleTxt = itemView.findViewById(R.id.titleTxt);
            durationTxt = itemView.findViewById(R.id.durationTxt);
            organizationTxt = itemView.findViewById(R.id.organizationTxt);

            deleteBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SharedClass.CertificationsData.remove(getAdapterPosition());
                    notifyDataSetChanged();
                }
            });
        }
    }
}