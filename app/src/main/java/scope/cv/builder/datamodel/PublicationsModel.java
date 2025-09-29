package scope.cv.builder.datamodel;

public class PublicationsModel {

    private String publisher, title, year, journal, description;

    public PublicationsModel() {
    }

    public PublicationsModel(String publisher, String title, String year, String journal, String description) {
        this.publisher = publisher;
        this.title = title;
        this.year = year;
        this.journal = journal;
        this.description = description;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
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

    public String getJournal() {
        return journal;
    }

    public void setJournal(String journal) {
        this.journal = journal;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
