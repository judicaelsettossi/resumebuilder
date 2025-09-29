package scope.cv.builder.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;

import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.R;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.adapters.PublicationsAdapter;
import scope.cv.builder.datamodel.PublicationsModel;

public class PublicationsFragment extends Fragment {

    RecyclerView hobbiesLV;
    EditText addItemBtn;
    PublicationsAdapter publicationsAdapter;
    DBManager dbManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.publication_edit_custom_one, container, false);

        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        hobbiesLV = view.findViewById(R.id.hobbiesLV);
        hobbiesLV.setLayoutManager(new LinearLayoutManager(getActivity()));
        publicationsAdapter = new PublicationsAdapter(getActivity());
        if (SharedClass.status == 2) {
            if (dbManager.showPublications().size() > 0) {
                if (SharedClass.PublicationsData.size()>0){
                    SharedClass.PublicationsData.clear();
                }
                SharedClass.PublicationsData = dbManager.showPublications();
                publicationsAdapter.notifyDataSetChanged();
            }
        }
        hobbiesLV.setAdapter(publicationsAdapter);

        addItemBtn = view.findViewById(R.id.addItemBtn);
        addItemBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showEditDialog();
            }
        });

        return view;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        //Saving data while orientation changes
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    public void showEditDialog() {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setContentView(R.layout.add_publications_custom);
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
        int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.50);
        dialog.getWindow().setLayout(width, height);

        final EditText etPublisher = dialog.findViewById(R.id.etPublisher);
        final EditText etTitle = dialog.findViewById(R.id.etTitle);
        final EditText etYear = dialog.findViewById(R.id.etYear);
        final EditText etJournal = dialog.findViewById(R.id.etJournal);
        final EditText etDescription = dialog.findViewById(R.id.etDescription);

        final Button addBtn = dialog.findViewById(R.id.addBtn);

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PublicationsModel publicationsModel = new PublicationsModel(etPublisher.getText().toString(), etTitle.getText().toString(),
                        etYear.getText().toString(), etJournal.getText().toString(), etDescription.getText().toString());
                SharedClass.PublicationsData.add(publicationsModel);
                publicationsAdapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

}
