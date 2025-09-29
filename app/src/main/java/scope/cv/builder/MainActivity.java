package scope.cv.builder;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;

import java.io.IOException;

import scope.cv.builder.Customization.FontsOverride;
import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.datamodel.Resume;
import scope.cv.builder.fragments.CertificationsFragment;
import scope.cv.builder.fragments.EducationFragment;
import scope.cv.builder.fragments.EssentialsFragment;
import scope.cv.builder.fragments.ExperienceFragment;
import scope.cv.builder.fragments.HobbiesFragment;
import scope.cv.builder.fragments.InterestsFragment;
import scope.cv.builder.fragments.LanguagesFragment;
import scope.cv.builder.fragments.PersonalInfoFragment;
import scope.cv.builder.fragments.PreviewFragment;
import scope.cv.builder.fragments.ProjectsFragment;
import scope.cv.builder.fragments.PublicationsFragment;
import scope.cv.builder.fragments.TestScoresFragment;
import scope.cv.builder.helper.ResumeFragment;

public class MainActivity extends AppCompatActivity {
    Button prevBtn, nextBtn;
    DBManager dbManager;
    private AdView mAdView;
    Typeface montserratBold, montserratSemiBold;
    DrawerLayout drawerLayout;
    OptionsAdapter optionsAdapter;
    private Resume resume;
    private String currentTitle;
    private String STATE_CURRENT_TITLE = "current title";
    ListView optionsLV;
    int flag = 0;
    String[] options = {"Personal Info", "Essential Skills", "Projects", "Education", "Experiences",
            "Certifications", "Publications", "Test Scores", "Interests", "Hobbies", "Languages", "Preview"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prevBtn = findViewById(R.id.prevBtn);
        nextBtn = findViewById(R.id.nextBtn);
        if (SharedClass.page>0){
            SharedClass.page=0;
        }

        montserratBold = Typeface.createFromAsset(getAssets(), "fonts/Montserrat-Medium.ttf");
        montserratSemiBold = Typeface.createFromAsset(getAssets(), "fonts/Montserrat-SemiBold.ttf");
        FontsOverride.setDefaultFont(MainActivity.this, "DEFAULT", "fonts/Montserrat-Regular.ttf");

        dbManager = new DBManager(this);
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        setupLayout();

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {}
        });

        mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

        optionsLV = findViewById(R.id.optionsLV);
        optionsAdapter = new OptionsAdapter();
        optionsLV.setAdapter(optionsAdapter);
        optionsLV.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                flag = i;
                optionsAdapter.notifyDataSetChanged();
                currentTitle = options[i];
                SharedClass.page = i;
                drawerLayout.closeDrawers();
                if (i == 0) {
                    openFragment(PersonalInfoFragment.newInstance(resume));
                } else if (i == 1) {
                    openFragment(EssentialsFragment.newInstance(resume));
                } else if (i == 2) {
                    openFragment(ProjectsFragment.newInstance(resume));
                } else if (i == 3) {
                    openFragment(EducationFragment.newInstance(resume));
                } else if (i == 4) {
                    openFragment(ExperienceFragment.newInstance(resume));
                } else if (i == 5) {
                    loadCertificationFragment();
                } else if (i == 6) {
                    loadPublicationsFragment();
                } else if (i == 7) {
                    loadTestScoresFragment();
                } else if (i == 8) {
                    loadInterestFragment();
                } else if (i == 9) {
                    loadHobbiesFragment();
                } else if (i == 10) {
                    loadLanguageFragment();
                } else if (i == 11) {
                    dbManager.insertPersonalInfo(PersonalInfoFragment.nameEditText.getText().toString(), PersonalInfoFragment.jobTitleEditText.getText().toString(),
                            PersonalInfoFragment.address1EditText.getText().toString(), PersonalInfoFragment.address2EditText.getText().toString()
                            , PersonalInfoFragment.phoneEditText.getText().toString(), PersonalInfoFragment.emailEditText.getText().toString(),
                            PersonalInfoFragment.input_objectives.getText().toString());
                    if (SharedClass.CertificationsData.size() > 0 && !PersonalInfoFragment.nameEditText.getText().toString().equals("") &&
                            SharedClass.PublicationsData.size() > 0 && SharedClass.interestsData.size() > 0 && SharedClass.HobbiesData.size() > 0
                            && SharedClass.languageData.size() > 0 && SharedClass.TestScoreData.size() > 0) {
                        for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                            dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                    SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                    PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                        }

                        for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                            dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                    SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                    SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                    PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                        }

                        for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                            dbManager.insertInterests(SharedClass.interestsData.get(a),
                                    PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                        }

                        for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                            dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                    PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                        }

                        for (int a = 0; a < SharedClass.languageData.size(); a++) {
                            dbManager.insertLanguages(SharedClass.languageData.get(a),
                                    PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                        }

                        for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                            dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                    SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                        }

                        openFragment(PreviewFragment.newInstance(resume));
                    } else {
                        try {
                            for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                        SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                        SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                        SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                                dbManager.insertInterests(SharedClass.interestsData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                                dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.languageData.size(); a++) {
                                dbManager.insertLanguages(SharedClass.languageData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                                dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                        SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                            }
                            openFragment(PreviewFragment.newInstance(resume));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });

        prevBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (SharedClass.page >= 0) {
                    --SharedClass.page;
                    if (SharedClass.page == 0) {
                        prevBtn.setVisibility(View.GONE);
                        nextBtn.setVisibility(View.VISIBLE);
                        SharedClass.page = 0;
                        currentTitle = options[0];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(PersonalInfoFragment.newInstance(resume));
                    } else if (SharedClass.page == 1) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[1];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(EssentialsFragment.newInstance(resume));
                    } else if (SharedClass.page == 2) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[2];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(ProjectsFragment.newInstance(resume));
                    } else if (SharedClass.page == 3) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[3];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(EducationFragment.newInstance(resume));
                    } else if (SharedClass.page == 4) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[4];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(ExperienceFragment.newInstance(resume));
                    } else if (SharedClass.page == 5) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[5];
                        getSupportActionBar().setTitle(currentTitle);
                        loadCertificationFragment();
                    } else if (SharedClass.page == 6) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[6];
                        getSupportActionBar().setTitle(currentTitle);
                        loadPublicationsFragment();
                    } else if (SharedClass.page == 7) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[7];
                        getSupportActionBar().setTitle(currentTitle);
                        loadTestScoresFragment();
                    } else if (SharedClass.page == 8) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[8];
                        getSupportActionBar().setTitle(currentTitle);
                        loadInterestFragment();
                    } else if (SharedClass.page == 9) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[9];
                        getSupportActionBar().setTitle(currentTitle);
                        loadHobbiesFragment();
                    } else if (SharedClass.page == 10) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[10];
                        getSupportActionBar().setTitle(currentTitle);
                        loadLanguageFragment();
                    } else if (SharedClass.page == 11) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.GONE);
                        currentTitle = options[11];
                        getSupportActionBar().setTitle(currentTitle);
                        dbManager.insertPersonalInfo(PersonalInfoFragment.nameEditText.getText().toString(), PersonalInfoFragment.jobTitleEditText.getText().toString(),
                                PersonalInfoFragment.address1EditText.getText().toString(), PersonalInfoFragment.address2EditText.getText().toString()
                                , PersonalInfoFragment.phoneEditText.getText().toString(), PersonalInfoFragment.emailEditText.getText().toString(),
                                PersonalInfoFragment.input_objectives.getText().toString());
                        if (SharedClass.CertificationsData.size() > 0 && !PersonalInfoFragment.nameEditText.getText().toString().equals("") &&
                                SharedClass.PublicationsData.size() > 0 && SharedClass.interestsData.size() > 0 && SharedClass.HobbiesData.size() > 0
                                && SharedClass.languageData.size() > 0 && SharedClass.TestScoreData.size() > 0) {
                            for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                        SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                        SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                        SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                                dbManager.insertInterests(SharedClass.interestsData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                                dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.languageData.size(); a++) {
                                dbManager.insertLanguages(SharedClass.languageData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                                dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                        SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                            }

                            openFragment(PreviewFragment.newInstance(resume));
                        } else {
                            try {
                                for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                    dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                            SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                    dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                            SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                            SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                                    dbManager.insertInterests(SharedClass.interestsData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                                    dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.languageData.size(); a++) {
                                    dbManager.insertLanguages(SharedClass.languageData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                                    dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                            SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                                }
                                openFragment(PreviewFragment.newInstance(resume));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        });

        nextBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (SharedClass.page <= 11) {
                    SharedClass.page++;
//                    Toast.makeText(MainActivity.this, SharedClass.page+"", Toast.LENGTH_SHORT).show();
                    if (SharedClass.page == 0) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.GONE);
                        currentTitle = options[0];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(PersonalInfoFragment.newInstance(resume));
                    } else if (SharedClass.page == 1) {
                        dbManager.insertPersonalInfo(PersonalInfoFragment.nameEditText.getText().toString(), PersonalInfoFragment.jobTitleEditText.getText().toString(),
                                PersonalInfoFragment.address1EditText.getText().toString(), PersonalInfoFragment.address2EditText.getText().toString()
                                , PersonalInfoFragment.phoneEditText.getText().toString(), PersonalInfoFragment.emailEditText.getText().toString(),
                                PersonalInfoFragment.input_objectives.getText().toString());
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[1];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(EssentialsFragment.newInstance(resume));
                    } else if (SharedClass.page == 2) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[2];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(ProjectsFragment.newInstance(resume));
                    } else if (SharedClass.page == 3) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[3];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(EducationFragment.newInstance(resume));
                    } else if (SharedClass.page == 4) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[4];
                        getSupportActionBar().setTitle(currentTitle);
                        openFragment(ExperienceFragment.newInstance(resume));
                    } else if (SharedClass.page == 5) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[5];
                        getSupportActionBar().setTitle(currentTitle);
                        loadCertificationFragment();
                    } else if (SharedClass.page == 6) {
                        if (SharedClass.CertificationsData.size() > 0) {
                            for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                        SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }
                        }
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[6];
                        getSupportActionBar().setTitle(currentTitle);
                        loadPublicationsFragment();
                    } else if (SharedClass.page == 7) {
                        if (SharedClass.PublicationsData.size() > 0) {
                            for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                        SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                        SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }
                        }
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[7];
                        getSupportActionBar().setTitle(currentTitle);
                        loadTestScoresFragment();
                    } else if (SharedClass.page == 8) {
                        nextBtn.setVisibility(View.VISIBLE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[8];
                        getSupportActionBar().setTitle(currentTitle);
                        loadInterestFragment();
                    } else if (SharedClass.page == 9) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[9];
                        getSupportActionBar().setTitle(currentTitle);
                        loadHobbiesFragment();
                    } else if (SharedClass.page == 10) {
                        prevBtn.setVisibility(View.VISIBLE);
                        nextBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[10];
                        getSupportActionBar().setTitle(currentTitle);
                        loadLanguageFragment();
                    } else if (SharedClass.page == 11) {
                        nextBtn.setVisibility(View.GONE);
                        prevBtn.setVisibility(View.VISIBLE);
                        currentTitle = options[11];
                        getSupportActionBar().setTitle(currentTitle);
                        dbManager.insertPersonalInfo(PersonalInfoFragment.nameEditText.getText().toString(), PersonalInfoFragment.jobTitleEditText.getText().toString(),
                                PersonalInfoFragment.address1EditText.getText().toString(), PersonalInfoFragment.address2EditText.getText().toString()
                                , PersonalInfoFragment.phoneEditText.getText().toString(), PersonalInfoFragment.emailEditText.getText().toString(),
                                PersonalInfoFragment.input_objectives.getText().toString());
                        if (SharedClass.CertificationsData.size() > 0 && !PersonalInfoFragment.nameEditText.getText().toString().equals("") &&
                                SharedClass.PublicationsData.size() > 0 && SharedClass.interestsData.size() > 0 && SharedClass.HobbiesData.size() > 0
                                && SharedClass.languageData.size() > 0 && SharedClass.TestScoreData.size() > 0) {
                            for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                        SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                        SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                        SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                                dbManager.insertInterests(SharedClass.interestsData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                                dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.languageData.size(); a++) {
                                dbManager.insertLanguages(SharedClass.languageData.get(a),
                                        PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                            }

                            for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                                dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                        SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                            }

                            openFragment(PreviewFragment.newInstance(resume));
                        } else {
                            try {
                                for (int a = 0; a < SharedClass.CertificationsData.size(); a++) {
                                    dbManager.insertCertificationInfo(SharedClass.CertificationsData.get(a).getTitle(),
                                            SharedClass.CertificationsData.get(a).getYear(), SharedClass.CertificationsData.get(a).getOrganization(),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.PublicationsData.size(); a++) {
                                    dbManager.insertPublication(SharedClass.PublicationsData.get(a).getPublisher(),
                                            SharedClass.PublicationsData.get(a).getTitle(), SharedClass.PublicationsData.get(a).getYear(),
                                            SharedClass.PublicationsData.get(a).getJournal(), SharedClass.PublicationsData.get(a).getDescription(),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.interestsData.size(); a++) {
                                    dbManager.insertInterests(SharedClass.interestsData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.HobbiesData.size(); a++) {
                                    dbManager.insertHobbies(SharedClass.HobbiesData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.languageData.size(); a++) {
                                    dbManager.insertLanguages(SharedClass.languageData.get(a),
                                            PersonalInfoFragment.nameEditText.getText().toString(), SharedClass.email);
                                }

                                for (int a = 0; a < SharedClass.TestScoreData.size(); a++) {
                                    dbManager.insertTestScores(SharedClass.TestScoreData.get(a).getTestname(), SharedClass.TestScoreData.get(a).getScore(),
                                            SharedClass.TestScoreData.get(a).getDate(), SharedClass.TestScoreData.get(a).getTestauuthority(), SharedClass.email);
                                }
                                openFragment(PreviewFragment.newInstance(resume));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        });

        Gson gson = new Gson();
        SharedPreferences mPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        String json = mPrefs.getString("SerializableObject", "");
        if (json.isEmpty())
            resume = Resume.createNewResume();
        else
            resume = gson.fromJson(json, Resume.class);

        if (savedInstanceState == null) {
            openFragment(PersonalInfoFragment.newInstance(resume));
            currentTitle = getString(R.string.navigation_personal_info);
        } else
            currentTitle = savedInstanceState.getString(STATE_CURRENT_TITLE);

        getSupportActionBar().setTitle(currentTitle);
    }

    public void loadHobbiesFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment hobby = fragmentManager.findFragmentByTag("hobby");
        if (hobby == null) {
            hobby = new HobbiesFragment();
        }

        getSupportActionBar().setTitle("Hobbies");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, hobby, "hobby");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void loadLanguageFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment language = fragmentManager.findFragmentByTag("language");
        if (language == null) {
            language = new LanguagesFragment();
        }

        getSupportActionBar().setTitle("Languages");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, language, "language");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void loadInterestFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment interest = fragmentManager.findFragmentByTag("interest");
        if (interest == null) {
            interest = new InterestsFragment();
        }

        getSupportActionBar().setTitle("Interests");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, interest, "interest");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void loadCertificationFragment() {

        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment certification = fragmentManager.findFragmentByTag("certification");
        if (certification == null) {
            certification = new CertificationsFragment();
        }

        getSupportActionBar().setTitle("Certifications");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, certification, "certification");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void loadPublicationsFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment publications = fragmentManager.findFragmentByTag("publications");
        if (publications == null) {
            publications = new PublicationsFragment();
        }

        getSupportActionBar().setTitle("Certifications");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, publications, "publications");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void loadTestScoresFragment() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment testscores = fragmentManager.findFragmentByTag("TestScores");
        if (testscores == null) {
            testscores = new TestScoresFragment();
        }

        getSupportActionBar().setTitle("Test Scores");
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.content_frame, testscores, "testscores");
        transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN); //setting animation for fragment transaction
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void rateapp() {
        Uri uri = Uri.parse("market://details?id=" + getPackageName());
        Intent myAppLinkToMarket = new Intent(Intent.ACTION_VIEW, uri);
        try {
            startActivity(myAppLinkToMarket);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, " unable to find market app", Toast.LENGTH_LONG).show();
        }
    }

    private void shareApp() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Resume Builder v-2019");
            String shareMessage = "\nEasiest way to create your resume\n\n";
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "choose one"));
        } catch (Exception e) {
            //e.toString();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        SharedPreferences mPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor prefsEditor = mPrefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(resume);
        prefsEditor.putString("SerializableObject", json);
        prefsEditor.apply();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CURRENT_TITLE, currentTitle);
    }

    private void setupLayout() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation);
        navigationView.setNavigationItemSelectedListener(
                new NavigationView.OnNavigationItemSelectedListener() {

                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        drawerLayout.closeDrawers();
                        currentTitle = item.getTitle().toString();
                        getSupportActionBar().setTitle(currentTitle);
                        return handleMenuItem(item);
                    }
                });
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.content_description_open_drawer,
                R.string.content_description_close_drawer) {
            @Override
            public void onDrawerOpened(View drawerView) {
                getSupportActionBar().setTitle(getString(R.string.steps));
                super.onDrawerOpened(drawerView);
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                getSupportActionBar().setTitle(currentTitle);
                super.onDrawerClosed(drawerView);
            }
        };
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private boolean handleMenuItem(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.action_personal_info:
                openFragment(PersonalInfoFragment.newInstance(resume));
                break;
            case R.id.action_essentials:
                openFragment(EssentialsFragment.newInstance(resume));
                break;
            case R.id.action_projects:
                openFragment(ProjectsFragment.newInstance(resume));
                break;
            case R.id.action_education:
                openFragment(EducationFragment.newInstance(resume));
                break;
            case R.id.action_experience:
                openFragment(ExperienceFragment.newInstance(resume));
                break;
            case R.id.action_preview:
                openFragment(PreviewFragment.newInstance(resume));
                break;
            default:
                return false;
        }
        return true;
    }

    private void openFragment(ResumeFragment fragment) {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.content_frame, fragment);
        fragmentTransaction.commit();
    }

    public class OptionsAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return options.length;
        }

        @Override
        public Object getItem(int i) {
            return options[i];
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            View rowView = View.inflate(MainActivity.this, R.layout.categories_cell, null);

            LinearLayout cell = rowView.findViewById(R.id.cell);
            TextView optionname = rowView.findViewById(R.id.optionname);
            optionname.setTypeface(montserratBold);
            optionname.setText(options[i]);

            if (flag == i) {
                optionname.setTypeface(montserratSemiBold);
                cell.setBackgroundResource(R.drawable.btn_bg_signin_solid);
                optionname.setTextColor(MainActivity.this.getResources().getColor(R.color.colorPrimaryDark));
            } else {
                cell.setBackground(null);
                optionname.setTextColor(MainActivity.this.getResources().getColor(R.color.white));
            }

            return rowView;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
