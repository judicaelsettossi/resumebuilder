package scope.cv.builder.adapters;

import androidx.annotation.NonNull;

import java.util.List;

import scope.cv.builder.datamodel.Experience;

public class ExperienceAdapter extends ResumeEventAdapter<Experience> {

    public ExperienceAdapter(@NonNull List<Experience> list,
                             ResumeEventOnClickListener resumeEventOnClickListener) {
        super(list, resumeEventOnClickListener);
    }
}
