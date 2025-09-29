package scope.cv.builder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.DialogFragment;

import com.github.clans.fab.FloatingActionButton;
import com.rengwuxian.materialedittext.MaterialEditText;

import java.util.Calendar;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import scope.cv.builder.SharedData.SharedClass;

public class CoverLetterTempelateOne extends AppCompatActivity {

    @BindView(R.id.btnShare)
    FloatingActionButton btnShare;
    @BindView(R.id.input_experience)
    MaterialEditText input_experience;
    @BindView(R.id.input_employer_name)
    MaterialEditText input_employer_name;
    @BindView(R.id.input_company_name)
    MaterialEditText input_company_name;
    @BindView(R.id.input_company_address)
    MaterialEditText input_company_address;

    @BindView(R.id.input_qualification)
    MaterialEditText input_qualification;
    @BindView(R.id.input_name)
    MaterialEditText inputName;
    @BindView(R.id.input_position)
    MaterialEditText inputPosition;
    @BindView(R.id.input_address1)
    MaterialEditText inputAddress1;
    @BindView(R.id.input_address2)
    MaterialEditText inputAddress2;
    @BindView(R.id.input_phone)
    MaterialEditText inputPhone;
    @BindView(R.id.input_email)
    MaterialEditText inputEmail;
    @BindView(R.id.input_ad_source)
    MaterialEditText inputAdSource;
    @BindView(R.id.input_date)
    MaterialEditText inputDate;
    @BindView(R.id.btnGenerateMyCover)
    CardView btnGenerateMyCover;
    @BindView(R.id.coverContainer)
    FrameLayout coverContainer;
    @BindView(R.id.dataEntryLayout)
    ScrollView dataEntryLayout;
    @BindView(R.id.txtCover)
    TextView txtCover;
    private DialogFragment fragment;

    SharedPreferences preferences;
    String name, job, address1, address2, phone, email, adsource, qualification, experience, date, employername, companyname, companyaddress = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cover_letter_tempelate_one);
        ButterKnife.bind(this);
        getValues();

        if (name != null) {
            inputName.setText(name);
            inputPosition.setText(job);
            inputAddress1.setText(address1);
            inputAddress2.setText(address2);
            inputPhone.setText(phone);
            inputEmail.setText(email);
            inputAdSource.setText(adsource);
            inputDate.setText(date);
            input_employer_name.setText(employername);
            input_company_name.setText(companyname);
            input_company_address.setText(companyaddress);
        }

        switch (SharedClass.template_no) {
            case 1:
                input_qualification.setText(qualification);
                input_qualification.setVisibility(View.VISIBLE);
                break;
            case 2:
                input_experience.setText(experience);
                input_experience.setVisibility(View.VISIBLE);
                break;
            case 3:
                input_experience.setText(experience);
                input_experience.setVisibility(View.VISIBLE);
                break;
            case 4:
                input_qualification.setText(qualification);
                input_qualification.setVisibility(View.VISIBLE);
                break;
        }

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                String shareBody = txtCover.getText().toString();
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, "Cover Letter");
                intent.putExtra(Intent.EXTRA_TEXT, shareBody);
                startActivity(Intent.createChooser(intent, "Share cover letter"));
            }
        });
    }

    @OnClick({R.id.input_date, R.id.btnGenerateMyCover})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.input_date:
                showDatePickerDialog();
                break;
            case R.id.btnGenerateMyCover:
                if (inputName.getText().toString().equals("")) {
                    inputName.setError("Required");
                } else if (inputPosition.getText().toString().equals("")) {
                    inputPosition.setError("Required");
                } else if (inputAddress1.getText().toString().equals("")) {
                    inputAddress1.setError("Required");
                } else if (inputAddress2.getText().toString().equals("")) {
                    inputAddress2.setError("Required");
                } else if (inputPhone.getText().toString().equals("")) {
                    inputPhone.setError("Required");
                } else if (inputEmail.getText().toString().equals("")) {
                    inputEmail.setError("Required");
                } else if (inputAdSource.getText().toString().equals("")) {
                    inputAdSource.setError("Required");
                } else if (SharedClass.template_no == 1 && input_qualification.getText().toString().equals("")) {
                    input_qualification.setError("Required");
                } else if (SharedClass.template_no == 2 && input_experience.getText().toString().equals("")) {
                    input_experience.setError("Required");
                } else if (inputDate.getText().toString().equals("")) {
                    inputDate.setError("Required");
                } else if (input_employer_name.getText().toString().equals("")) {
                    input_employer_name.setError("Required");
                } else if (input_company_name.getText().toString().equals("")) {
                    input_company_name.setError("Required");
                } else if (input_company_address.getText().toString().equals("")) {
                    input_company_address.setError("Required");
                } else {
                    SharedClass.flag = 1;
                    coverContainer.setVisibility(View.VISIBLE);
                    dataEntryLayout.setVisibility(View.GONE);

                    switch (SharedClass.template_no) {
                        case 0:
                            StringBuilder sb = new StringBuilder();
                            sb.append(inputName.getText().toString() + "\n" + inputAddress1.getText().toString() + "\n" + inputAddress2.getText().toString() + "\n" + inputPhone.getText().toString() + "\n" + inputEmail.getText().toString() + "\n\n");
                            sb.append("Date: " + inputDate.getText().toString());
                            sb.append("\n\n" + input_employer_name.getText().toString() + "\nHuman Resources Department\n" + input_company_name.getText().toString() + "\n" + input_company_address.getText().toString() + "\n\n");
                            sb.append("Dear sir,");
                            sb.append("\n\nGreetings!\n\n");
                            sb.append("I am very interested in applying for a position as " + inputPosition.getText().toString() + " at " + input_company_name.getText().toString() + ", as posted on your ad in the " + inputAdSource.getText().toString() + ". As someone new to the professional field, I am eager to learn and develop my skills, and work for a career which I believe will make me a good addition to your team. I can say with confidence that my enthusiasm to work and my perspective on details coupled with my educational background and internship experience has prepared me for a role in your company.");
                            sb.append("\n\nIt is with confidence that I can say I am very competent at my job, and that I will be a good addition to your team in the future. Attached is a copy of my resume, as requested. I could also provide you with a list of references if you wish. Please do not hesitate to contact me via the details stated above. I look forward to hearing from you soon.");
                            sb.append("\n\nSincerely,\n" +
                                    inputName.getText().toString() + "\n");

                            txtCover.setText(sb.toString());
                            break;
                        case 1:
                            StringBuilder sb1 = new StringBuilder();
                            sb1.append(inputName.getText().toString() + "\n" + inputAddress1.getText().toString() + "\n" + inputAddress2.getText().toString() + "\n" + inputPhone.getText().toString() + "\n" + inputEmail.getText().toString() + "\n\n");
                            sb1.append("Date: " + inputDate.getText().toString());
                            sb1.append("\n\n" + input_employer_name.getText().toString() + "\nHuman Resources Department\n" + input_company_name.getText().toString() + "\n" + input_company_address.getText().toString() + "\n\n");
                            sb1.append("Dear sir,");
                            sb1.append("\n\nGreetings!\n\n");
                            sb1.append("I found your job opening ad on " + inputAdSource.getText().toString() + " and I am interested in applying for the Human Resources Department at your company.");
                            sb1.append("\n\nI graduated with a degree in " + input_qualification.getText().toString() + ". Currently, I am working as a professional at the human resources department. The experience that I have garnered in my current position has led me to believe that I am going to be a solid addition to your team.");
                            sb1.append("\n\nI have attached a copy of my resume as you requested, along with other necessary documents. My references are available upon request. Please do not hesitate to call me regarding the application at any time. You may reach me via phone at " + inputPhone.getText().toString() + " or email me at " + inputEmail.getText().toString() + ".");
                            sb1.append("\n\nThank you very much for this job opportunity; I look forward to hearing from you soon.");
                            sb1.append("\n\nSincerely,\n" +
                                    inputName.getText().toString() + "\n");
                            txtCover.setText(sb1.toString());
                            break;
                        case 2:
                            StringBuilder sb2 = new StringBuilder();
                            sb2.append(inputName.getText().toString() + "\n" + inputAddress1.getText().toString() + "\n" + inputAddress2.getText().toString() + "\n" + inputPhone.getText().toString() + "\n" + inputEmail.getText().toString() + "\n\n");
                            sb2.append("Date: " + inputDate.getText().toString());
                            sb2.append("\n\n" + input_employer_name.getText().toString() + "\nHuman Resources Department\n" + input_company_name.getText().toString() + "\n" + input_company_address.getText().toString() + "\n\n");
                            sb2.append("Dear sir,");
                            sb2.append("\n\nGreetings!\n\n");
                            sb2.append("I came across your ad for a banking vacancy from " + inputAdSource.getText().toString() + " and I am very interested in applying for the job.");
                            sb2.append("\n\nI am a professional banker with "+input_experience.getText().toString()+" years of experience under my belt. I believe that the experience I have with my current employer has more than equipped me for the challenges that your company may present. The skills that make me an efficient and effective banker will be useful for your team, which will make me a positive contribution to your staff.");
                            sb2.append("\n\nAlong with this letter is a copy of my resume for you to review. My references are available upon request, so please do not hesitate to call me regarding the application. You may reach me via my phone at "+inputPhone.getText().toString()+" or you may opt to email me at "+inputEmail.getText().toString()+".");
                            sb2.append("\n\nThank you for this wonderful opportunity, I look forward to hearing from you soon.");
                            sb2.append("\n\nSincerely,\n" +
                                    inputName.getText().toString() + "\n");
                            txtCover.setText(sb2.toString());
                            break;
                        case 3:
                            StringBuilder sb3 = new StringBuilder();
                            sb3.append(inputName.getText().toString() + "\n" + inputAddress1.getText().toString() + "\n" + inputAddress2.getText().toString() + "\n" + inputPhone.getText().toString() + "\n" + inputEmail.getText().toString() + "\n\n");
                            sb3.append("Date: " + inputDate.getText().toString());
                            sb3.append("\n\n" + input_employer_name.getText().toString() + "\nHuman Resources Department\n" + input_company_name.getText().toString() + "\n" + input_company_address.getText().toString() + "\n\n");
                            sb3.append("Dear sir,");
                            sb3.append("\n\nGreetings!\n\n");
                            sb3.append("I am interested in applying as an accountant for your company, as stated in the ad from "+inputAdSource.getText().toString()+".");
                            sb3.append("\n\nI graduated with an Accountancy degree. I have been working as an accountant for "+input_experience.getText().toString()+" year, my last employer. The number of years I have working in this path has led me to believe that I will be a good addition to your team.");
                            sb3.append("\n\nAlong with this letter is a copy of my resume, where you will find a more extensive version of my work history. Please do not hesitate to contact me via phone or email, as provided, at any time. Thank you for this opportunity. I look forward for the chance to speak with you soon.");
                            sb3.append("\n\nSincerely,\n" +
                                    inputName.getText().toString() + "\n");
                            txtCover.setText(sb3.toString());
                            break;
                        case 4:
                            StringBuilder sb4 = new StringBuilder();
                            sb4.append(inputName.getText().toString() + "\n" + inputAddress1.getText().toString() + "\n" + inputAddress2.getText().toString() + "\n" + inputPhone.getText().toString() + "\n" + inputEmail.getText().toString() + "\n\n");
                            sb4.append("Date: " + inputDate.getText().toString());
                            sb4.append("\n\n" + input_employer_name.getText().toString() + "\nHuman Resources Department\n" + input_company_name.getText().toString() + "\n" + input_company_address.getText().toString() + "\n\n");
                            sb4.append("Dear sir,");
                            sb4.append("\n\nGreetings!\n\n");
                            sb4.append("I found your job vacancy ad on "+inputAdSource.getText().toString()+" and I am very interested in filling in the post as a Graphic Designer at "+input_company_name.getText().toString()+".");
                            sb4.append("\n\nI graduated from "+input_qualification.getText().toString()+" with a degree in Fashion Design. I have experience as "+inputPosition.getText().toString()+", which allowed me to be more flexible with my designs and techniques, which is why I believe that I will be a good addition to your company.");
                            sb4.append("\n\nAttached is a copy of my resume and design portfolio for you to review. Should you decide that I have the capacity and skills to be part of your team, please do not hesitate to call me at "+inputPhone.getText().toString()+" or send me an email at "+inputEmail.getText().toString()+" so that we may discuss the opportunity further.");
                            sb4.append("\n\nI look forward to speaking with you soon.");
                            sb4.append("\n\nSincerely,\n" +
                                    inputName.getText().toString() + "\n");
                            txtCover.setText(sb4.toString());
                            break;
                    }

                    storeValues();
                }
                break;
        }
    }

    @Override
    public void onBackPressed() {
        if (SharedClass.flag == 1) {
            coverContainer.setVisibility(View.GONE);
            dataEntryLayout.setVisibility(View.VISIBLE);
            SharedClass.flag = 0;
        } else {
            super.onBackPressed();
        }
    }

    public void onDateSet(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        inputDate.setText(day + "-" + (month + 1) + "-" + year);
    }

    private void showDatePickerDialog() {
        if (fragment == null) {
            fragment = new DatePickerFragment();
        }
        fragment.show(getSupportFragmentManager(), "datePicker");
    }


    public void storeValues() {
        preferences = PreferenceManager.getDefaultSharedPreferences(CoverLetterTempelateOne.this);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("name", inputName.getText().toString());
        editor.putString("position", inputPosition.getText().toString());
        editor.putString("address1", inputAddress1.getText().toString());
        editor.putString("address2", inputAddress2.getText().toString());
        editor.putString("phone", inputPhone.getText().toString());
        editor.putString("email", inputEmail.getText().toString());
        editor.putString("adsource", inputAdSource.getText().toString());
        editor.putString("qualification", input_qualification.getText().toString());
        editor.putString("experience", input_experience.getText().toString()+" year");
        editor.putString("date", inputDate.getText().toString());
        editor.putString("empname", input_employer_name.getText().toString());
        editor.putString("companyname", input_company_name.getText().toString());
        editor.putString("companyaddress", input_company_address.getText().toString());
        editor.apply();
        editor.commit();
    }

    public void getValues() {
        preferences = PreferenceManager.getDefaultSharedPreferences(CoverLetterTempelateOne.this);
        name = preferences.getString("name", "");
        job = preferences.getString("position", "");
        address1 = preferences.getString("address1", "");
        address2 = preferences.getString("address2", "");
        phone = preferences.getString("phone", "");
        email = preferences.getString("email", "");
        adsource = preferences.getString("adsource", "");
        qualification = preferences.getString("qualification", "");
        experience = preferences.getString("experience", "");
        date = preferences.getString("date", "");
        employername = preferences.getString("empname", "");
        companyname = preferences.getString("companyname", "");
        companyaddress = preferences.getString("companyaddress", "");
    }

}
