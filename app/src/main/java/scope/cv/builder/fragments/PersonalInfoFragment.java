package scope.cv.builder.fragments;


import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.rengwuxian.materialedittext.MaterialEditText;
import com.squareup.picasso.Picasso;

import java.io.IOException;

import de.hdodenhof.circleimageview.CircleImageView;
import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.R;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.datamodel.PersonalInfo;
import scope.cv.builder.datamodel.Resume;
import scope.cv.builder.helper.ResumeFragment;
import scope.cv.builder.helper.TextChangeListener;

public class PersonalInfoFragment extends ResumeFragment {

    private static final int PICK_IMAGE_REQUEST = 1;
    public static CircleImageView profile_image;
    public static MaterialEditText nameEditText;
    public static MaterialEditText emailEditText;
    public static MaterialEditText input_objectives;
    public static MaterialEditText jobTitleEditText;
    public static MaterialEditText address1EditText;
    public static MaterialEditText address2EditText;
    public static MaterialEditText phoneEditText;
    DBManager dbManager;

    public static ResumeFragment newInstance(Resume resume) {
        ResumeFragment fragment = new PersonalInfoFragment();
        fragment.setResume(resume);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_personal_info, container, false);

        final PersonalInfo personalInfo = getResume().personalInfo;
        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        }catch (IOException e){
            e.printStackTrace();
        }

        profile_image = root.findViewById(R.id.profile_image);
        input_objectives = root.findViewById(R.id.input_objectives);
        profile_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openFileChooser();
            }
        });

        nameEditText = root.findViewById(R.id.input_name);
        nameEditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setName(s.toString());
            }
        });

        jobTitleEditText = root.findViewById(R.id.input_job_title);
        jobTitleEditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setJobTitle(s.toString());
            }
        });

        address1EditText = root.findViewById(R.id.input_address1);
        address1EditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setAddressLine1(s.toString());
            }
        });

        address2EditText = root.findViewById(R.id.input_address2);
        address2EditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setAddressLine2(s.toString());
            }
        });

        phoneEditText = root.findViewById(R.id.input_phone);
        phoneEditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setPhone(s.toString());
            }
        });

        emailEditText = root.findViewById(R.id.input_email);
        emailEditText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                personalInfo.setEmail(s.toString());
            }
        });

        if (dbManager.showPersonalInfo().size()>0 && SharedClass.status == 2){
            nameEditText.setText(dbManager.showPersonalInfo().get(0).getName());
            jobTitleEditText.setText(dbManager.showPersonalInfo().get(0).getJobtitle());
            address1EditText.setText(dbManager.showPersonalInfo().get(0).getAddressone());
            address2EditText.setText(dbManager.showPersonalInfo().get(0).getAddresstwo());
            phoneEditText.setText(dbManager.showPersonalInfo().get(0).getPhone());
            emailEditText.setText(dbManager.showPersonalInfo().get(0).getEmail());
            input_objectives.setText(dbManager.showPersonalInfo().get(0).getObjective());
        }

        return root;
    }

    private void openFileChooser() {
        Intent intent=new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        String[] mimeTypes = {"image/jpeg", "image/png"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES,mimeTypes);
        startActivityForResult(intent,PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK)
            switch (requestCode){
                case PICK_IMAGE_REQUEST:
                    SharedClass.mImageUri = data.getData();
                    String[] filePathColumn = { MediaStore.Images.Media.DATA };
                    // Get the cursor
                    Cursor cursor = getActivity().getContentResolver().query(SharedClass.mImageUri, filePathColumn, null, null, null);
                    cursor.moveToFirst();
                    int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                    SharedClass.imgDecodableString = cursor.getString(columnIndex);
                    cursor.close();
                    Picasso.get().load("file://" + SharedClass.imgDecodableString).into(profile_image);
                    break;
            }
    }

}
