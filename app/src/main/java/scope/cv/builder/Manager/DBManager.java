package scope.cv.builder.Manager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import scope.cv.builder.SharedData.SharedClass;
import scope.cv.builder.datamodel.CertificationsModel;
import scope.cv.builder.datamodel.PersonalInfoModel;
import scope.cv.builder.datamodel.PublicationsModel;
import scope.cv.builder.datamodel.TestScoreModel;

public class DBManager {

    public String DATABASE_NAME = "resumedb.sqlite";
    static final int DATABASE_VERSION = 3;
    final Context context;
    SQLiteDatabase db;
    DatabaseHelper DBHelper;

    public DBManager(Context ctx) {
        this.context = ctx;
        DBHelper = new DatabaseHelper(context);
    }

    private class DatabaseHelper extends SQLiteOpenHelper {


        public DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);

        }

        @Override
        public void onCreate(SQLiteDatabase db) {

        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        }

        @Override
        public void onOpen(SQLiteDatabase db) {
            super.onOpen(db);
            db.disableWriteAheadLogging();
        }

    }

    // ---opens the database---
    public DBManager open() throws SQLException {
        db = DBHelper.getWritableDatabase();
        return this;
    }

    public void createDataBase() throws IOException {

        boolean mDataBaseExist = checkDataBase();

        if (mDataBaseExist) {
            // do nothing - database already exist

        } else {

            DBHelper.getReadableDatabase();

            try {
                copyDataBase();
            } catch (IOException e) {
                throw new Error("Error copying database");
            }
        }
    }

    /**
     * This method checks whether database is exists or not
     **/
    private boolean checkDataBase() {
        SQLiteDatabase checkDB = null;

        try {
            String myPath = context.getDatabasePath(DATABASE_NAME).getPath()
                    .toString();

            checkDB = SQLiteDatabase.openDatabase(myPath, null,
                    SQLiteDatabase.OPEN_READONLY);
        } catch (SQLiteException e) {
            // database does't exist yet.
        }

        if (checkDB != null) {
            checkDB.close();
        }

        return checkDB != null ? true : false;
    }

    public long copyDataBase() throws IOException {
        String DB_PATH = context.getDatabasePath(DATABASE_NAME).getPath()
                .toString();

        // Open your local db as the input stream
        InputStream myInput = context.getAssets().open(DATABASE_NAME);

        // Path to the just created empty db
        String outFileName = DB_PATH;

        // Open the empty db as the output stream
        OutputStream myOutput = new FileOutputStream(outFileName);

        // transfer bytes from the inputfile to the outputfile
        byte[] buffer = new byte[1024];
        int length;
        while ((length = myInput.read(buffer)) > 0) {
            myOutput.write(buffer, 0, length);
        }

        // Close the streams
        myOutput.flush();
        myOutput.close();
        myInput.close();
        return length;
    }

    public void insertPersonalInfo(String name, String job, String addressone, String addresstwo, String phone, String email, String objective) {
        String query = "select * from personalinfo where email = ?";
        String[] selection = {name};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            Log.d("msg", "already exists");
        } else {
            ContentValues cv = new ContentValues();
            cv.put("name", name);
            cv.put("jobtitle", job);
            cv.put("addressone", addressone);
            cv.put("addresstwo", addresstwo);
            cv.put("phone", phone);
            cv.put("email", email);
            cv.put("objective", objective);
            long obj = db.insert("personalinfo", null, cv);
            if (obj > 0) {
                Log.d("msg", "info added");
            } else {
                Log.d("msg", "Failed");
            }
        }
    }

    public void insertCertificationInfo(String title, String duration, String organization, String resumename, String email) {
        String query = "select * from certification where resumename = ? and title = ?";
        String[] selection = {resumename, title};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("title", title);
            cv.put("duration", duration);
            cv.put("organization", organization);
            cv.put("resumename", resumename);
            cv.put("email", email);
            db.update("certification", cv, "resumename = ? and title = ?", new String[]{resumename, title});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("title", title);
            cv.put("duration", duration);
            cv.put("organization", organization);
            cv.put("resumename", resumename);
            cv.put("email", email);
            long obj = db.insert("certification", null, cv);
            if (obj > 0) {
                Log.d("msg", "Certification added");
            } else {
                Log.d("msg", "failed");
            }
        }
    }

    public void insertPublication(String publisher, String title, String year, String journal, String description, String resumename, String email) {
        String query = "select * from publication where resumename = ? and publisher = ?";
        String[] selection = {resumename, publisher};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("publisher", publisher);
            cv.put("title", title);
            cv.put("year", year);
            cv.put("journal", journal);
            cv.put("description", description);
            cv.put("resumename", resumename);
            cv.put("email", email);
            db.update("publication", cv, "resumename = ? and publisher = ?", new String[]{resumename, publisher});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("publisher", publisher);
            cv.put("title", title);
            cv.put("year", year);
            cv.put("journal", journal);
            cv.put("description", description);
            cv.put("resumename", resumename);
            cv.put("email", email);
            long obj = db.insert("publication", null, cv);
            if (obj > 0) {
                Toast.makeText(context, "Publication added Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void insertInterests(String interestname, String resumename, String email) {
        String query = "select * from interest where interestname = ? and resumename = ?";
        String[] selection = {interestname, resumename};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("interestname", interestname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            db.update("interest", cv, "interestname = ? and resumename = ?", new String[]{interestname, resumename});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("interestname", interestname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            long obj = db.insert("interest", null, cv);
            if (obj > 0) {
                Toast.makeText(context, "Interest added Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void insertHobbies(String hobbyname, String resumename, String email) {
        String query = "select * from hobbies where hobbyname = ? and resumename = ?";
        String[] selection = {hobbyname, resumename};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("hobbyname", hobbyname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            db.update("hobbies", cv, "hobbyname = ? and resumename = ?", new String[]{hobbyname, resumename});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("hobbyname", hobbyname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            long obj = db.insert("hobbies", null, cv);
            if (obj > 0) {
                Toast.makeText(context, "Hobbies added Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void insertLanguages(String languagesname, String resumename, String email) {
        String query = "select * from languages where languagesname = ? and resumename = ?";
        String[] selection = {languagesname, resumename};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("languagesname", languagesname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            db.update("languages", cv, "languagesname = ? and resumename = ?", new String[]{languagesname, resumename});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("languagesname", languagesname);
            cv.put("resumename", resumename);
            cv.put("email", email);
            long obj = db.insert("languages", null, cv);
            if (obj > 0) {
                Toast.makeText(context, "Languages added Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void insertTestScores(String testname, String score, String date, String authority, String email) {
        String query = "select * from testscores where testname = ? and date = ?";
        String[] selection = {testname, date};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.getCount() > 0) {
            ContentValues cv = new ContentValues();
            cv.put("testname", testname);
            cv.put("score", score);
            cv.put("date", date);
            cv.put("authority", authority);
            cv.put("email", email);
            db.update("testscores", cv, "testname = ? and date = ?", new String[]{testname, date});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("testname", testname);
            cv.put("score", score);
            cv.put("date", date);
            cv.put("authority", authority);
            cv.put("email", email);
            long obj = db.insert("testscores", null, cv);
            if (obj > 0) {
                Toast.makeText(context, "Test Scores added Successful", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }


    public List<CertificationsModel> showCertifications() {
        List<CertificationsModel> data = new ArrayList<>();
        String query = "select * from certification where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                CertificationsModel certificationsModel = new CertificationsModel();
                certificationsModel.setTitle(cursor.getString(1));
                certificationsModel.setYear(cursor.getString(2));
                certificationsModel.setOrganization(cursor.getString(3));
                certificationsModel.setResumename(cursor.getString(4));
                data.add(certificationsModel);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<PublicationsModel> showPublications() {
        List<PublicationsModel> data = new ArrayList<>();
        String query = "select * from publication where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                PublicationsModel publicationsModel = new PublicationsModel();
                publicationsModel.setPublisher(cursor.getString(1));
                publicationsModel.setTitle(cursor.getString(2));
                publicationsModel.setYear(cursor.getString(3));
                publicationsModel.setJournal(cursor.getString(4));
                publicationsModel.setDescription(cursor.getString(5));
                data.add(publicationsModel);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<String> showInterests() {
        List<String> data = new ArrayList<>();
        String query = "select * from interest where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                String interest = cursor.getString(1);
                data.add(interest);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<String> showHobbies() {
        List<String> data = new ArrayList<>();
        String query = "select * from hobbies where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                String hobbies = cursor.getString(1);
                data.add(hobbies);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<String> showLanguages() {
        List<String> data = new ArrayList<>();
        String query = "select * from languages where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                String language = cursor.getString(1);
                data.add(language);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<TestScoreModel> showTestScores() {
        List<TestScoreModel> data = new ArrayList<>();
        String query = "select * from testscores where email = ?";
        String[] selection = {SharedClass.email};
        Cursor cursor = db.rawQuery(query, selection);
        if (cursor.moveToFirst()) {
            do {
                TestScoreModel testScoreModel = new TestScoreModel();
                testScoreModel.setTestname(cursor.getString(1));
                testScoreModel.setScore(cursor.getString(2));
                testScoreModel.setDate(cursor.getString(3));
                testScoreModel.setTestauuthority(cursor.getString(4));
                data.add(testScoreModel);
            } while (cursor.moveToNext());
        }
        return data;
    }

    public List<PersonalInfoModel> showPersonalInfo() {
        List<PersonalInfoModel> data = new ArrayList<>();
        String query = "select * from personalinfo";
            Cursor cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                do {
                    PersonalInfoModel publicationsModel = new PersonalInfoModel();
                    publicationsModel.setName(cursor.getString(1));
                    publicationsModel.setJobtitle(cursor.getString(2));
                    publicationsModel.setAddressone(cursor.getString(3));
                    publicationsModel.setAddresstwo(cursor.getString(4));
                    publicationsModel.setPhone(cursor.getString(5));
                    publicationsModel.setEmail(cursor.getString(6));
                    publicationsModel.setObjective(cursor.getString(7));
                    data.add(publicationsModel);
                } while (cursor.moveToNext());
                cursor.close();
            }
        return data;
    }

}


