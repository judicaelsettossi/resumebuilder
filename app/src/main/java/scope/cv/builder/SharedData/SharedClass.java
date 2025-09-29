package scope.cv.builder.SharedData;

import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

import scope.cv.builder.datamodel.CertificationsModel;
import scope.cv.builder.datamodel.PublicationsModel;
import scope.cv.builder.datamodel.TestScoreModel;

public class SharedClass {

    public static int template_no = 0;
    public static int flag, page = 0;
    public static int status = 0; // 1 for create 2 for manage
    public static String email;
    public static List<String> interestsData = new ArrayList<>();
    public static List<String> languageData = new ArrayList<>();
    public static List<String> HobbiesData = new ArrayList<>();
    public static List<CertificationsModel> CertificationsData = new ArrayList<>();
    public static List<PublicationsModel> PublicationsData = new ArrayList<>();
    public static List<TestScoreModel> TestScoreData = new ArrayList<>();
    public static Uri mImageUri = null;
    public static String imgDecodableString = null;
    public static StringBuilder htmlContent = new StringBuilder();

}
