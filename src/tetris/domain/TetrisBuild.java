package tetris.domain;

import java.sql.Date;

public class TetrisBuild {
    private String buildId;
    private String categoryId;
    private String categoryName;
    private String title;
    private String difficulty;
    private String keySequence;
    private String summary;
    private Date createdAt;

    public TetrisBuild() {
    }

    public TetrisBuild(String buildId, String categoryId, String categoryName,
                       String title, String difficulty, String keySequence,
                       String summary, Date createdAt) {
        this.buildId = buildId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.title = title;
        this.difficulty = difficulty;
        this.keySequence = keySequence;
        this.summary = summary;
        this.createdAt = createdAt;
    }

    public String getBuildId() { return buildId; }
    public void setBuildId(String buildId) { this.buildId = buildId; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getKeySequence() { return keySequence; }
    public void setKeySequence(String keySequence) { this.keySequence = keySequence; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}