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
import scope.cv.builder.adapters.CertificationsAdapter;
import scope.cv.builder.datamodel.CertificationsModel;

public class CertificationsFragment extends Fragment {

    RecyclerView hobbiesLV;
    EditText addItemBtn;
    CertificationsAdapter certificationsAdapter;
    DBManager dbManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.certification_edit_custom_one, container, false);

        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        hobbiesLV = view.findViewById(R.id.hobbiesLV);
        hobbiesLV.setLayoutManager(new LinearLayoutManager(getActivity()));
        certificationsAdapter = new CertificationsAdapter(getActivity());
        if (SharedClass.status == 2) {
            if (dbManager.showCertifications().size() > 0) {
                if (SharedClass.CertificationsData.size()>0){
                    SharedClass.CertificationsData.clear();
                }
                SharedClass.CertificationsData = dbManager.showCertifications();
                certificationsAdapter.notifyDataSetChanged();
            }
        }
        hobbiesLV.setAdapter(certificationsAdapter);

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
        dialog.setContentView(R.layout.add_certifications_custom);
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
        int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.50);
        dialog.getWindow().setLayout(width, height);

        final EditText etTitle = dialog.findViewById(R.id.etTitle);
        final EditText etDuration = dialog.findViewById(R.id.etDuration);
        final EditText etOrganization = dialog.findViewById(R.id.etOrganization);

        final Button addBtn = dialog.findViewById(R.id.addBtn);

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CertificationsModel certificationsModel = new CertificationsModel(etTitle.getText().toString(), etDuration.getText().toString(), etOrganization.getText().toString());
                SharedClass.CertificationsData.add(certificationsModel);
                certificationsAdapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

}
