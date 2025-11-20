package nl.tudelft.ewi.group19a.primeexambank.models;

public enum QuestionType {
    MCQ("Multiple Choice"),
    OPEN("Open Question"),
    BOX("Box"),
    LATEX("Custom");

    private final String label;

    QuestionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
