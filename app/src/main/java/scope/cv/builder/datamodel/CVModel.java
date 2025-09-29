package scope.cv.builder.datamodel;

public class CVModel {

    private String key, email, url;

    public CVModel() {
    }

    public CVModel(String key, String email, String url) {
        this.key = key;
        this.email = email;
        this.url = url;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
