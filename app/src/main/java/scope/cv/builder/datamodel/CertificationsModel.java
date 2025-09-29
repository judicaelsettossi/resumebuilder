package scope.cv.builder.datamodel;

public class CertificationsModel {

    private String title, year, organization, resumename;//1st

    public CertificationsModel() {   // Blank Constructor//2nd
    }

    public CertificationsModel(String title, String year, String organization) { // Parameterized constructor
        this.title = title;
        this.year = year;
        this.organization = organization;
    }

    public String getResumename() {
        return resumename;
    }

    public void setResumename(String resumename) {
        this.resumename = resumename;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }
}
