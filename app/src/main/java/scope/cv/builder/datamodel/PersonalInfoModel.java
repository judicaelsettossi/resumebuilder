package scope.cv.builder.datamodel;

public class PersonalInfoModel {

    private String name, jobtitle, addressone, addresstwo, phone, email, objective;

    public PersonalInfoModel() {
    }

    public PersonalInfoModel(String name, String jobtitle, String addressone, String addresstwo, String phone, String email, String objective) {
        this.name = name;
        this.jobtitle = jobtitle;
        this.addressone = addressone;
        this.addresstwo = addresstwo;
        this.phone = phone;
        this.email = email;
        this.objective = objective;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJobtitle() {
        return jobtitle;
    }

    public void setJobtitle(String jobtitle) {
        this.jobtitle = jobtitle;
    }

    public String getAddressone() {
        return addressone;
    }

    public void setAddressone(String addressone) {
        this.addressone = addressone;
    }

    public String getAddresstwo() {
        return addresstwo;
    }

    public void setAddresstwo(String addresstwo) {
        this.addresstwo = addresstwo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getObjective() {
        return objective;
    }

    public void setObjective(String objective) {
        this.objective = objective;
    }
}
