package scope.cv.builder.fragments;

import static android.content.Context.MODE_PRIVATE;
import static scope.cv.builder.ResourceFileProvider.FOLDER_RAW;
import static scope.cv.builder.ResourceFileProvider.TYPE_IMAGE;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Picture;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintJob;
import android.print.PrintManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ShareCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StorageTask;
import com.google.firebase.storage.UploadTask;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import scope.cv.builder.Customization.FontsOverride;
import scope.cv.builder.Manager.DBManager;
import scope.cv.builder.R;
import scope.cv.builder.ResourceFileProviderTwo;
import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.datamodel.CVModel;
import scope.cv.builder.datamodel.Experience;
import scope.cv.builder.datamodel.PersonalInfo;
import scope.cv.builder.datamodel.Project;
import scope.cv.builder.datamodel.Resume;
import scope.cv.builder.datamodel.School;
import scope.cv.builder.helper.ResumeFragment;

public class PreviewFragment extends ResumeFragment {
    boolean boolean_permission;
    public static Bitmap bitScroll;
    ScrollView viewone;
    File imagePath;
    String mPath;
    String path;
    private static final int MY_PERMISSIONS_REQUEST_CODE = 123;
    
    WebView webView;
    DBManager dbManager;
    final int PICK_IMAGE = 100;
    final int PICK_File = 101;
    private Uri mImageUri = null;
    private StorageReference mStorageRef;
    private StorageTask mUploadTask;
    List<CVModel> cvData = new ArrayList<>();
    KProgressHUD hud;
    DatabaseReference reference;

    private static final String AUTHORITY =
            "scope.cv.builder";

    public static ResumeFragment newInstance(Resume resume) {
        ResumeFragment fragment = new PreviewFragment();
        fragment.setResume(resume);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_preview, container, false);
        FontsOverride.setDefaultFont(getActivity(), "DEFAULT", "fonts/ProximaNovaReg.ttf");
        webView = view.findViewById(R.id.webView);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        viewone = view.findViewById(R.id.view);
        if (SharedClass.htmlContent.length()>0){
            SharedClass.htmlContent.setLength(0);
        }
        reference = FirebaseDatabase.getInstance().getReference("Resume");
        mStorageRef = FirebaseStorage.getInstance().getReference("Resume");

        if (Build.VERSION.SDK_INT >= 24) {
            try {
                Method m = StrictMode.class.getMethod("disableDeathOnFileUriExposure");
                m.invoke(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        dbManager = new DBManager(getActivity());
        dbManager.open();
        try {
            dbManager.createDataBase();
        } catch (IOException e) {
            e.printStackTrace();
        }

        Resume resume = getResume();
        PersonalInfo personalInfo = resume.personalInfo;

        SharedClass.htmlContent.append(String.format("<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "<title>Resume</title>\n" +
                "<meta charset=UTF-8>\n" +
                "<link rel=\"shortcut icon\" href=https://ssl.gstatic.com/docs/documents/images/kix-favicon6.ico>\n"));


        switch (SharedClass.template_no) {
            case 0:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_six.css\">\n"));
                break;
            case 1:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_seven.css\">\n"));
                break;
            case 2:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_eight.css\">\n"));
                break;
            case 3:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_nine.css\">\n"));
                break;
            case 4:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_ten.css\">\n"));
                break;
            case 5:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_eleven.css\">\n"));
                break;
            case 6:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_twelve.css\">\n"));
                break;
            case 7:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_thirteen.css\">\n"));
                break;
            case 8:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_fourteen.css\">\n"));
                break;
            case 9:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_fifteen.css\">\n"));
                break;
            case 10:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_sixteen.css\">\n"));
                break;
            case 11:
                SharedClass.htmlContent.append(String.format("<link rel=\"stylesheet\" type=\"text/css\" href=\"file:///android_asset/style_seventeen.css\">\n"));
                break;
        }

        SharedClass.htmlContent.append(String.format("</head>\n" +
                "<body>\n" +
                "<div id=contents>\n" +
                "<style type=text/css>@import url('https://themes.googleusercontent.com/fonts/css?kit=xTOoZr6X-i3kNg7pYrzMsnEzyYBuwf3lO_Sc3Mw9RUVbV0WvE1cEyAoIq5yYZlSc');</style>\n" +
                "<p class=\"c2 c29\"><span class=c19></span></p>\n" +
                "<a id=t.b7144d62fc47a2bfcf177a3c3dd72df0e868051e></a>\n" +
                "<a id=t.0></a>\n" +
                "<table class=c23>\n" +
                "            <tbody>\n" +
                "                <tr class=\"c21\">\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n"));

        SharedClass.htmlContent.append(String.format("<img class=\"profile\" src=\"file://" + SharedClass.imgDecodableString + "\" height=\"100\" width=\"100\" alt=\"\" />"));

        SharedClass.htmlContent.append(String.format("                        <p class=\"c6 c12 title\" id=\"h.4prkjmzco10w\"><span>%s</span></p>\n" +
                "                        <p class=\"c33 subtitle\" id=\"h.o2iwx3vdck7p\"><span class=\"c20\">%s</span></p>\n" +
                "                    </td>\n" +
                "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh4.googleusercontent.com/j7t3_XjsJ1PHIrgcWuJOWmQ2fFs9q-TT_LNTDfAXGnVu49aapNgutWcfK1k7pPzGtsu9lOvPynvLW07b_KwpVV0ituspJAXOQ_IBZyN087cqGsXawUahO2qDRCQZ8-qq4esAcP7M\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                "                        <h1 class=\"c3\" id=\"h.lf5wiiqsu4ub\"><span>%s</span></h1>\n" +
                "                        <p class=\"c6\"><span class=\"c7\">%s</span></p>\n" +
                "                        <p class=\"c6\"><span class=\"c25\">%s</span></p>\n" +
                "                        <p class=\"c0\"><span class=\"c10 c8\">%s</span></p>\n" +
                "                        <p class=\"c6\"><span class=\"c8 c10\">%s</span></p>\n" +
                "                    </td>\n" +
                "                </tr>", personalInfo.getName(), personalInfo.getJobTitle(), personalInfo.getName(), personalInfo.getAddressLine1(), personalInfo.getAddressLine2(), personalInfo.getPhone(), personalInfo.getEmail()));

        if (!resume.skills.isEmpty()) {
            SharedClass.htmlContent.append(String.format("\n" +
                    "                <tr class=\"c27\">\n" +
                    "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c6\" style=\"color:white\"><span class=\"c24\">ㅡ</span></p>\n" +
                    "                        <h1 class=\"c9\" id=\"h.61e3cm1p1fln\"><span class=\"c16\">" + getString(R.string.hint_skills) + "</span></h1></td>\n" +
                    "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/n8bZfGajkthDbPpbjeiRJ4w7rNUmj1iFxdZKCHUOVnfH9FgHVt5EBo3vOYIIoE3augYQ_DCZJUzdlStyJ5RaldVrSG36sTE0CjIot2qaiJ3YRyr2i87bt9Y9d0ngdseS9PpG0HzM\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                    "                        <p class=\"c3\"><span class=\"c7\">%s</span></p>\n" +
                    "                    </td>\n" +
                    "                </tr>", resume.skills));
        }
        if (!resume.languages.isEmpty()) {
            SharedClass.htmlContent.append(String.format("\n" +
                    "                <tr class=\"c27\">\n" +
                    "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c6\" style=\"color:white\"><span class=\"c24\">ㅡ</span></p>\n" +
                    "                        <h1 class=\"c9\" id=\"h.61e3cm1p1fln\"><span class=\"c16\">" + getString(R.string.hint_languages) + "</span></h1></td>\n" +
                    "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/n8bZfGajkthDbPpbjeiRJ4w7rNUmj1iFxdZKCHUOVnfH9FgHVt5EBo3vOYIIoE3augYQ_DCZJUzdlStyJ5RaldVrSG36sTE0CjIot2qaiJ3YRyr2i87bt9Y9d0ngdseS9PpG0HzM\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                    "                        <p class=\"c3\"><span class=\"c7\">%s</span></p>\n" +
                    "                    </td>\n" +
                    "                </tr>", resume.languages));
        }
        if (resume.schools.size() != 0) {
            SharedClass.htmlContent.append("\n" +
                    "                <tr class=\"c27\">\n" +
                    "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c6\" style=\"color:white\"><span class=\"c24\">ㅡ</span></p>\n" +
                    "                        <h1 class=\"c9\" id=\"h.tk538brb1kdf\"><span class=\"c16\">" + getString(R.string.education) + "</span></h1></td>\n" +
                    "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n");
            boolean first = true;
            for (School school : resume.schools) {
                SharedClass.htmlContent.append(String.format("<h2 class=\"%s\" id=\"h.u3uy0857ab2n\"><span class=\"c5\">%s </span><span class=\"c30 c5\">/ %s</span></h2>\n" +
                        "                        <h3 class=\"c2\" id=\"h.re1qtuma0rpm\"><span class=\"c1\">%s</span></h3>\n" +
                        "                        <p class=\"c32\"><span class=\"c7\">%s</span></p>\n", first ? "c3" : "c14", school.getSchoolName(), school.getDegree(), school.getLocation(), school.getDescription()));
                first = false;
            }
            SharedClass.htmlContent.append("</td>\n" +
                    "                </tr>");
        }
        if (resume.projects.size() != 0) {
            SharedClass.htmlContent.append("\n" +
                    "                <tr class=\"c27\">\n" +
                    "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c6\" style=\"color:white\"><span class=\"c24\">ㅡ</span></p>\n" +
                    "                        <h1 class=\"c9\" id=\"h.tk538brb1kdf\"><span class=\"c16\">" + getString(R.string.hint_project_name) + "</span></h1></td>\n" +
                    "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n");
            boolean first = true;
            for (Project project : resume.projects) {
                SharedClass.htmlContent.append(String.format("<h2 class=\"%s\" id=\"h.u3uy0857ab2n\"><span class=\"c5\">%s </span><span class=\"c30 c5\">/ %s</span></h2>\n" +
                        "                        <p class=\"c32\"><span class=\"c7\">%s</span></p>\n", first ? "c3" : "c14", project.getName(), project.getDetail(), project.getDescription()));
                first = false;
            }
            SharedClass.htmlContent.append("</td>\n" +
                    "                </tr>");
        }
        if (resume.experience.size() != 0) {
            SharedClass.htmlContent.append("\n" +
                    "                <tr class=\"c27\">\n" +
                    "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                    "                        <p class=\"c6\" style=\"color:white\"><span class=\"c24\">ㅡ</span></p>\n" +
                    "                        <h1 class=\"c9\" id=\"h.tk538brb1kdf\"><span class=\"c16\">" + getString(R.string.navigation_experience) + "</span></h1></td>\n" +
                    "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n");
            boolean first = true;
            for (Experience experience : resume.experience) {
                SharedClass.htmlContent.append(String.format("<h2 class=\"%s\" id=\"h.u3uy0857ab2n\"><span class=\"c5\">%s </span><span class=\"c30 c5\">/ %s</span></h2>\n" +
                        "                        <h3 class=\"c2\" id=\"h.re1qtuma0rpm\"><span class=\"c1\">%s</span></h3>\n" +
                        "                        <p class=\"c32\"><span class=\"c7\">%s</span></p>\n", first ? "c3" : "c14", experience.getCompany(), experience.getLocation(), experience.getJobTitle(), experience.getDescription()));
                first = false;
            }
            SharedClass.htmlContent.append("</td>\n" +
                    "                </tr>");
        }
        SharedClass.htmlContent.append("<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Certifications</span></h1></td>\n");

        if (dbManager.showCertifications().size() > 0) {
            for (int i = 0; i < dbManager.showCertifications().size(); i++) {
                SharedClass.htmlContent.append("<td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                        "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                        "                        <h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showCertifications().get(i).getOrganization() + "</h2>\n" +
                        "                        <h3 class=\"c2\" id=\"h.80m0megl6m3e\"><span class=\"c1\">Year " + dbManager.showCertifications().get(i).getYear() + "</span></h3>\n" +
                        "                        <p class=\"c22\"><span class=\"c7\">" + dbManager.showCertifications().get(i).getResumename() + " and " + dbManager.showCertifications().get(i).getOrganization() + "</span></p>\n" +
                        "                    </td>\n");
            }
        }

        SharedClass.htmlContent.append("</tr>\n" +
                "\t\t\t\t<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Publication</span></h1></td>\n");

        if (dbManager.showPublications().size() > 0) {
            for (int i = 0; i < dbManager.showTestScores().size(); i++) {
                SharedClass.htmlContent.append("<td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                        "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                        "                        <h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showPublications().get(i).getJournal() + " & </span><span class=\"c30 c5\">" + dbManager.showPublications().get(i).getPublisher() + "</span></h2>\n" +
                        "                        <h3 class=\"c2\" id=\"h.80m0megl6m3e\"><span class=\"c1\">" + dbManager.showPublications().get(i).getYear() + "</span></h3>\n" +
                        "                        <p class=\"c22\"><span class=\"c7\">" + dbManager.showPublications().get(i).getDescription() + "</span></p>\n" +
                        "                    </td>\n");
            }
        }

        SharedClass.htmlContent.append("</tr>\n" +
                "\t\t\t\t<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Test Scores</span></h1></td>\n");

        if (dbManager.showTestScores().size() > 0) {
            for (int i = 0; i < dbManager.showTestScores().size(); i++) {
                SharedClass.htmlContent.append("<td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                        "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n" +
                        "                        <h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showTestScores().get(i).getTestname() + "</h2>\n" +
                        "                        <h3 class=\"c2\" id=\"h.80m0megl6m3e\"><span class=\"c1\">" + dbManager.showTestScores().get(i).getDate() + "</span></h3>\n" +
                        "                        <p class=\"c22\"><span class=\"c7\">" + dbManager.showTestScores().get(i).getTestauuthority() + " and Scores " + dbManager.showTestScores().get(i).getScore() + "</span></p>\n" +
                        "                    </td>\n");
            }
        }

        SharedClass.htmlContent.append("</tr>\n");

        SharedClass.htmlContent.append("\t\t\t\t<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Interests</span></h1></td>\n" +
                "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n");

        if (dbManager.showInterests().size() > 0) {
            for (int i = 0; i < dbManager.showInterests().size(); i++) {
                SharedClass.htmlContent.append("<h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showInterests().get(i) + ", " + "</h2>");
            }
        }

        SharedClass.htmlContent.append("</td>\n" +
                "                </tr>\n");


        SharedClass.htmlContent.append("\t\t\t\t<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Hobbies</span></h1></td>\n" +
                "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n");

        if (dbManager.showHobbies().size() > 0) {
            for (int i = 0; i < dbManager.showHobbies().size(); i++) {
                SharedClass.htmlContent.append("<h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showHobbies().get(i) + ", " + "</h2>");
            }
        }

        SharedClass.htmlContent.append("</td>\n" +
                "                </tr>\n" +
                "\t\t\t\t<tr>\n" +
                "                    <td class=\"c26\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c6\"><span class=\"c24\">ㅡ</span></p>\n" +
                "                        <h1 class=\"c9\" id=\"h.gbnhrfggwdei\"><span class=\"c16\">Languages</span></h1></td>\n" +
                "                    <td class=\"c4\" colspan=\"1\" rowspan=\"1\">\n" +
                "                        <p class=\"c2\"><span style=\"overflow: hidden; display: inline-block; margin: 0.00px 0.00px; border: 0.00px solid #000000; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px); width: 418.00px; height: 2.67px;\"><img alt=\"\" src=\"https://lh3.googleusercontent.com/mHa-vKPs6UyIolEA1WAfw5QImTNS6aOocOGo3Tm6nvEmrpkwnGHOlrHDL6Ycg4XQajObsQzREr0T4N_RElPvK-E8k-7XtTILbH68xrwQ_nZUH-AIzdzGzMeGKhin1XonYvRwNgU6\" style=\"width: 418.00px; height: 2.67px; margin-left: 0.00px; margin-top: 0.00px; transform: rotate(0.00rad) translateZ(0px); -webkit-transform: rotate(0.00rad) translateZ(0px);\" title=\"horizontal line\"></span></p>\n");

        if (dbManager.showLanguages().size() > 0) {
            for (int i = 0; i < dbManager.showLanguages().size(); i++) {
                SharedClass.htmlContent.append("<h2 class=\"c3\" id=\"h.y1q60llsp3ln\"><span class=\"c5\">" + dbManager.showLanguages().get(i) + ", " + "</h2>");
            }
        }

        SharedClass.htmlContent.append("</td>\n" +
                "                </tr>");
        SharedClass.htmlContent.append("</tbody>\n" +
                "</table>\n" +
                "<p class=\"c2 c11\"><span class=\"c30 c5\"></span></p>\n" +
                "</div>\n" +
                "</body>\n" +
                "</html>");
        webView.loadDataWithBaseURL(null, SharedClass.htmlContent.toString(), "text/html", "utf-8", null);
        webView.getSettings().setUseWideViewPort(true);
//        createWebPrintJob(webView);
        return view;
    }

    public void shareAssetFile(String fileName) {

        File outputFile = new File(Environment.getExternalStoragePublicDirectory
                (Environment.DIRECTORY_DOWNLOADS), "OFA.pdf");
        Uri uri = Uri.fromFile(outputFile);

        Intent share = new Intent();
        share.setAction(Intent.ACTION_SEND);
        share.setType("application/pdf");
        share.putExtra(Intent.EXTRA_STREAM, uri);
        String shareMessage = "\nMy Resume\n";
        share.putExtra(Intent.EXTRA_TEXT, shareMessage);

        startActivity(Intent.createChooser(share, "choose one"));

    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.print, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_print) {
            createWebPrintJob(webView);
            webView.setWebViewClient(new WebViewClient() {

                @Override
                public void onPageFinished(WebView view, String url) {
                    try {
                        Picture picture = view.capturePicture();
                        Bitmap b = Bitmap.createBitmap(
                                picture.getWidth(), picture.getHeight(), Bitmap.Config.ARGB_8888);
                        Canvas c = new Canvas(b);
                        picture.draw(c);

                        FileOutputStream fos = null;
                        try {
                            fos = getActivity().openFileOutput("razapage.jpg", MODE_PRIVATE);
                            if (fos != null) {
                                b.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                                fos.close();
                            }
                        } catch (Exception e) {
                            System.out.println("-----error--" + e);
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }
            });
        }
        if (item.getItemId() == R.id.send_other) {

            Intent intent = new Intent();
            intent.setType("application/pdf");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(intent, PICK_IMAGE);

        }

        if (item.getItemId() == R.id.share) {

                bitScroll = getBitmapFromView(viewone, viewone.getChildAt(0).getHeight(), viewone.getChildAt(0).getWidth());
                saveBitmap(bitScroll);
                createPdf();


                Uri imageUri = FileProvider.getUriForFile(
                        getActivity(),
                        "scope.cv.builder.provider", //(use your app signature + ".provider" )
                        new File(mPath));
                Intent sharingIntent = new Intent(Intent.ACTION_SEND);
                Uri screenshotUri = Uri.fromFile(new File(mPath));
                try {
                    InputStream stream = getActivity().getContentResolver().openInputStream(imageUri);
                } catch (FileNotFoundException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                sharingIntent.setType("image/jpeg");
                sharingIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                startActivity(Intent.createChooser(sharingIntent, "Share image using"));

        }
        if (item.getItemId() == R.id.share_other) {

            try {
                try {
                    ResourceFileProviderTwo.Builder
                            .from(getActivity())
                            .setDirectory(FOLDER_RAW)
                            .setFileName("resumee")
                            .setFileExtension("pdf")
                            .setFileType(TYPE_IMAGE)
                            .build()
                            .shareFile();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return super.onOptionsItemSelected(item);
    }

    private Bitmap getBitmapFromView(View view, int height, int width) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null)
            bgDrawable.draw(canvas);
        else
            canvas.drawColor(Color.WHITE);
        view.draw(canvas);
        return bitmap;
    }

    public void saveBitmap(Bitmap bitmap) {

        Date now = new Date();
        android.text.format.DateFormat.format("yyyy-MM-dd_hh:mm:ss", now);
        mPath = Environment.getExternalStorageDirectory().toString() + "/" + now + ".jpeg";
        imagePath = new File(mPath);

        FileOutputStream fos;
        try {
            fos = new FileOutputStream(imagePath);
            bitmap.compress(Bitmap.CompressFormat.PNG, 50, fos);
            fos.flush();
            fos.close();
            Toast.makeText(getActivity(), imagePath.getAbsolutePath() + "", Toast.LENGTH_LONG).show();
            Log.e("ImageSave", "Saveimage");
        } catch (FileNotFoundException e) {
            Log.e("GREC", e.getMessage(), e);
        } catch (IOException e) {
            Log.e("GREC", e.getMessage(), e);
        }
    }

    private void createPdf() {
        File folder = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/Signature/");

        if (!folder.exists()) {
            boolean success = folder.mkdir();
        }

        path = folder.getAbsolutePath();
        path = path + "/" + "signature_pdf_" + System.currentTimeMillis() + ".pdf";
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(bitScroll.getWidth(), bitScroll.getHeight(), 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();


        Paint paint = new Paint();
        paint.setColor(Color.parseColor("#ffffff"));
        canvas.drawPaint(paint);


        Bitmap bitmap = Bitmap.createScaledBitmap(bitScroll, bitScroll.getWidth(), bitScroll.getHeight(), true);

        paint.setColor(Color.BLUE);
        canvas.drawBitmap(bitmap, 0, 0, null);
        document.finishPage(page);
        File filePath = new File(path);
        try {
            document.writeTo(new FileOutputStream(filePath));
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), "Something wrong: " + e.toString(), Toast.LENGTH_LONG).show();
        }

        // close the document
        document.close();

    }

    protected void checkPermission() {
        if (ContextCompat.checkSelfPermission(
                getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                + ContextCompat.checkSelfPermission(
                getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {

// Do something, when permissions not granted
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    || ActivityCompat.shouldShowRequestPermissionRationale(
                    getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
            ) {

                ActivityCompat.requestPermissions(
                        getActivity(),
                        new String[]{

                                Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                        },
                        MY_PERMISSIONS_REQUEST_CODE
                );
//
            } else {

                ActivityCompat.requestPermissions(
                        getActivity(),
                        new String[]{

                                Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                        },
                        MY_PERMISSIONS_REQUEST_CODE
                );
            }
        } else {

            boolean_permission = true;

        }
    }

    private void uploadFile() {
        hud = KProgressHUD.create(getActivity())
                .setStyle(KProgressHUD.Style.ANNULAR_DETERMINATE)
                .setLabel("Please wait")
                .setMaxProgress(100)
                .show();
        if (mImageUri != null) {
            StorageReference fileReference = mStorageRef.child(System.currentTimeMillis()
                    + "." + getFileExtension(mImageUri));

            mUploadTask = fileReference.putFile(mImageUri)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {

                            fileReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    String url = uri.toString();
                                    registerUser(url);
                                }
                            });
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            KProgressHUD.create(getActivity()).dismiss();
                            Toast.makeText(getActivity(), "Registration Failed", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                            KProgressHUD.create(getActivity()).dismiss();
                            double progress = (100.0 * taskSnapshot.getBytesTransferred() / taskSnapshot.getTotalByteCount());
//                            mProgressBar.setProgress((int) progress);
                        }
                    });
        } else {
            hud.dismiss();
            Toast.makeText(getActivity(), "No file selected", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case MY_PERMISSIONS_REQUEST_CODE: {
// When request is cancelled, the results array are empty
                if (
                        (grantResults.length > 0) &&
                                (grantResults[0]
                                        + grantResults[1]

                                        == PackageManager.PERMISSION_GRANTED
                                )
                ) {
// Permissions are granted
                    boolean_permission = true;

                } else {
                    checkPermission();
// Permissions are denied
                }
                return;
            }
        }
    }

    private void registerUser(final String imgurl) {
        String key = reference.push().getKey();
        CVModel cvModel = new CVModel(key, SharedClass.email, imgurl);
        reference.child(key).setValue(cvModel, new DatabaseReference.CompletionListener() {
            @Override
            public void onComplete(@Nullable DatabaseError databaseError, @NonNull DatabaseReference databaseReference) {

                reference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (cvData.size() > 0) {
                            cvData.clear();
                        }
                        for (DataSnapshot cvSnapshot : dataSnapshot.getChildren()) {
                            CVModel cv = cvSnapshot.getValue(CVModel.class);
                            cvData.add(cv);
                        }

                        if (cvData.size() > 0) {
                            hud.dismiss();
                            ShareCompat.IntentBuilder.from(getActivity())
                                    .setType("text/plain")
                                    .setChooserTitle("Share CV")
                                    .setText(cvData.get(cvData.size() - 1).getUrl())
                                    .startChooser();
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }
                });

            }
        });
    }

    private String getFileExtension(Uri uri) {
        ContentResolver cR = getActivity().getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(cR.getType(uri));
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK)
            switch (requestCode) {
                case PICK_IMAGE:
                    mImageUri = data.getData();
                    uploadFile();
                    break;
                case PICK_File:
                    Uri filePath = data.getData();
                    Toast.makeText(getActivity(), filePath + "", Toast.LENGTH_SHORT).show();
                    break;
            }
    }

    private void createWebPrintJob(WebView webView) {

        // Get a PrintManager instance
        PrintManager printManager = (PrintManager) getActivity()
                .getSystemService(Context.PRINT_SERVICE);

        // Get a print adapter instance
        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter();

        // Create a print job with name and adapter instance
        String jobName = "Raza.pdf";
        PrintJob printJob = printManager.print(jobName, printAdapter,
                new PrintAttributes.Builder().build());
    }

}
