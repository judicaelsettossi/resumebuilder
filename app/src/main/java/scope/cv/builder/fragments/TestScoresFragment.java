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
import scope.cv.builder.adapters.TestScoresAdapter;
import scope.cv.builder.datamodel.TestScoreModel;

public class TestScoresFragment extends Fragment {

    RecyclerView hobbiesLV;
    EditText addItemBtn;
    TestScoresAdapter testScoresAdapter;
    DBManager dbManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.testscores_edit_custom_one, container, false);

        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        hobbiesLV = view.findViewById(R.id.hobbiesLV);
        hobbiesLV.setLayoutManager(new LinearLayoutManager(getActivity()));
        testScoresAdapter = new TestScoresAdapter(getActivity());

        if (SharedClass.status == 2) {
            if (dbManager.showTestScores().size() > 0) {
                if (SharedClass.TestScoreData.size()>0){
                    SharedClass.TestScoreData.clear();
                }
                SharedClass.TestScoreData = dbManager.showTestScores();
                testScoresAdapter.notifyDataSetChanged();
            }
        }
        hobbiesLV.setAdapter(testScoresAdapter);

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
        dialog.setContentView(R.layout.add_testscore_custom);
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
        int height = (int) (getResources().getDisplayMetrics().heightPixels * 0.50);
        dialog.getWindow().setLayout(width, height);

        final EditText etTestName = dialog.findViewById(R.id.etTestName);
        final EditText etScore = dialog.findViewById(R.id.etScore);
        final EditText etDate = dialog.findViewById(R.id.etDate);
        final EditText etTestAuthority = dialog.findViewById(R.id.etTestAuthority);
        final Button addBtn = dialog.findViewById(R.id.addBtn);

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TestScoreModel testScoreModel = new TestScoreModel(etTestName.getText().toString(), etScore.getText().toString(), etDate.getText().toString()
                        , etTestAuthority.getText().toString());
                SharedClass.TestScoreData.add(testScoreModel);
                testScoresAdapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

}
