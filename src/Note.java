public class Note implements Comparable<Note> {
    private int id;
    private int ownerId;
    private String title;
    private String content;
    private String category;
    private String tags;
    private String sharedWith;

    public Note(int id, int ownerId, String title, String content,
                String category, String tags, String sharedWith) {
        this.id = id;
        this.ownerId = ownerId;
        this.title = title;
        this.content = content;
        this.category = category;
        this.tags = tags;
        this.sharedWith = sharedWith == null ? "" : sharedWith;
    }

    public int getId() { return id; }
    public int getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getCategory() { return category; }
    public String getTags() { return tags; }
    public String getSharedWith() { return sharedWith; }

    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setCategory(String category) { this.category = category; }
    public void setTags(String tags) { this.tags = tags; }
    public void setSharedWith(String sharedWith) { this.sharedWith = sharedWith; }

    public boolean isSharedWith(int employeeId) {
        if (sharedWith == null || sharedWith.trim().isEmpty()) return false;
        String[] ids = sharedWith.split(";");
        for (String value : ids) {
            if (value.trim().equals(String.valueOf(employeeId))) return true;
        }
        return false;
    }

    @Override
    public int compareTo(Note other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    @Override
    public String toString() {
        return "Note #" + id + " | " + title + " | " + category
                + " | Tags: " + tags + " | Owner ID: " + ownerId
                + (sharedWith.isEmpty() ? " | Private" : " | Shared with: " + sharedWith)
                + "\n   " + content;
    }
}
