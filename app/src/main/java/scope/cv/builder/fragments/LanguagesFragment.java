package scope.cv.builder.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;

import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.R;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.adapters.LanguagesAdapter;
import scope.cv.builder.adapters.ProficiencyAdapter;

public class LanguagesFragment extends Fragment {

    RecyclerView languagesLV;
    EditText addItemBtn;
    LanguagesAdapter languagesAdapter;
    DBManager dbManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.languages_edit_custom_one, container, false);

        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        languagesLV = view.findViewById(R.id.languagesLV);
        languagesLV.setLayoutManager(new LinearLayoutManager(getActivity()));
        languagesAdapter = new LanguagesAdapter(getActivity());

        if (SharedClass.status == 2) {
            if (dbManager.showLanguages().size() > 0) {
                if (SharedClass.languageData.size()>0){
                    SharedClass.languageData.clear();
                }
                SharedClass.languageData = dbManager.showLanguages();
                languagesAdapter.notifyDataSetChanged();
            }
        }
        languagesLV.setAdapter(languagesAdapter);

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
        dialog.setContentView(R.layout.add_language_custom);
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
        int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.50);
        dialog.getWindow().setLayout(width, height);

        final EditText etLanguage = dialog.findViewById(R.id.etLanguage);
        final Spinner proficiencySpinner = dialog.findViewById(R.id.proficiencySpinner);
        ProficiencyAdapter proficiencyAdapter = new ProficiencyAdapter(getActivity());
        proficiencySpinner.setAdapter(proficiencyAdapter);
        final Button addBtn = dialog.findViewById(R.id.addBtn);

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedClass.languageData.add(etLanguage.getText().toString() + " (" + proficiencySpinner.getSelectedItem().toString() + ")");
                languagesAdapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

}
