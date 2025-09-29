package scope.cv.builder.adapters;

import androidx.annotation.NonNull;

import java.util.List;

import scope.cv.builder.datamodel.School;

public class SchoolsAdapter extends ResumeEventAdapter<School> {

    public SchoolsAdapter(@NonNull List<School> list,
                          ResumeEventOnClickListener resumeEventOnClickListener) {
        super(list, resumeEventOnClickListener);
    }
}