package scope.cv.builder.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.rengwuxian.materialedittext.MaterialEditText;

import scope.cv.builder.R;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.datamodel.Resume;
import scope.cv.builder.helper.ResumeFragment;
import scope.cv.builder.helper.TextChangeListener;

public class EssentialsFragment extends ResumeFragment {

    public static ResumeFragment newInstance(Resume resume) {
        ResumeFragment fragment = new EssentialsFragment();
        fragment.setResume(resume);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root =
                inflater.inflate(R.layout.fragment_essentials, container, false);

        final Resume resume = getResume();

        MaterialEditText skillsText = root.findViewById(R.id.input_skills);
        skillsText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                resume.skills = s.toString();
            }
        });
        MaterialEditText languagesText = root.findViewById(R.id.input_languages);
        languagesText.addTextChangedListener(new TextChangeListener() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                resume.languages = s.toString();
            }
        });

        if (SharedClass.status==2){
            skillsText.setText(resume.skills);
            languagesText.setText(resume.languages);
        }

        return root;
    }
}
