package scope.cv.builder.adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import scope.cv.builder.R;

public class ProficiencyAdapter extends BaseAdapter {

    Context context;
    String[] proficiency = {"Native", "Professional", "Fluent"};

    public ProficiencyAdapter(Context context) {
        this.context = context;
    }

    @Override
    public int getCount() {
        return proficiency.length;
    }

    @Override
    public Object getItem(int i) {
        return proficiency[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View rowView = View.inflate(context, R.layout.profiency_custom, null);

        TextView proficiencyTxt = rowView.findViewById(R.id.proficiencyTxt);
        proficiencyTxt.setText(proficiency[i]);

        return rowView;
    }
}
