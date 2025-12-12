import java.io.Serializable;

public class TextAnalysisResult implements Serializable {
    private final String filePath;
    private final String maxLine;
    private final int wordCount;
    private final int lineNumber;

    public TextAnalysisResult(String filePath, String maxLine, int wordCount, int lineNumber) {
        this.filePath = filePath;
        this.maxLine = maxLine;
        this.wordCount = wordCount;
        this.lineNumber = lineNumber;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getMaxLine() {
        return maxLine;
    }

    public int getWordCount() {
        return wordCount;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public String toString() {
        return "Файл: " + filePath + System.lineSeparator() +
                "Номер рядка: " + lineNumber + System.lineSeparator() +
                "Кількість слів: " + wordCount + System.lineSeparator() +
                "Рядок: " + maxLine;
    }
}
