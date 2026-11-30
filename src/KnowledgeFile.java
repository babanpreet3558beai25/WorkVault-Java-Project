public class KnowledgeFile {
    private int id;
    private int ownerId;
    private String fileName;
    private String fileType;
    private String category;
    private String filePath;
    private String sharedWith;

    public KnowledgeFile(int id, int ownerId, String fileName, String fileType,
                         String category, String filePath, String sharedWith) {
        this.id = id;
        this.ownerId = ownerId;
        this.fileName = fileName;
        this.fileType = fileType;
        this.category = category;
        this.filePath = filePath;
        this.sharedWith = sharedWith == null ? "" : sharedWith;
    }

    public int getId() { return id; }
    public int getOwnerId() { return ownerId; }
    public String getFileName() { return fileName; }
    public String getFileType() { return fileType; }
    public String getCategory() { return category; }
    public String getFilePath() { return filePath; }
    public String getSharedWith() { return sharedWith; }

    public boolean isSharedWith(int employeeId) {
        if (sharedWith == null || sharedWith.trim().isEmpty()) return false;
        for (String idText : sharedWith.split(";")) {
            if (idText.trim().equals(String.valueOf(employeeId))) return true;
        }
        return false;
    }

    public void setSharedWith(String sharedWith) {
        this.sharedWith = sharedWith == null ? "" : sharedWith;
    }

    @Override
    public String toString() {
        return "File #" + id + " | " + fileName + " | " + fileType
                + " | " + category + " | Path: " + filePath
                + (sharedWith.isEmpty() ? " | Private" : " | Shared with: " + sharedWith);
    }
}
