package scope.cv.builder.datamodel;

public class TestScoreModel {

    private String testname, score, date, testauuthority;

    public TestScoreModel() {
    }

    public TestScoreModel(String testname, String score, String date, String testauuthority) {
        this.testname = testname;
        this.score = score;
        this.date = date;
        this.testauuthority = testauuthority;
    }

    public String getTestauuthority() {
        return testauuthority;
    }

    public void setTestauuthority(String testauuthority) {
        this.testauuthority = testauuthority;
    }

    public String getTestname() {
        return testname;
    }

    public void setTestname(String testname) {
        this.testname = testname;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
