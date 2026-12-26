package nevg.carpmap2.Models.DTO.Mail;


import java.time.LocalDateTime;

public class MailDetailsDTO {

    private Long id;

    private String name;

    private String email;

    private String subject;

    private String message;

    private LocalDateTime addedDate;

    private boolean isRead;


    private boolean deleted;
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    private LocalDateTime deletedAt;
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    private Long deletedBy;
    public Long getDeletedBy() { return deletedBy; }
    public void setDeletedBy(Long deletedBy) { this.deletedBy = deletedBy; }

    private LocalDateTime readAt;
    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }

    private Long readBy;
    public Long getReadBy() { return readBy; }
    public void setReadBy(Long readBy) { this.readBy = readBy; }

    private String reader;
    public String getReader() { return reader; }
    public void setReader(String reader) { this.reader = reader; }

    private String deleter;
    public String getDeleter() { return deleter; }
    public void setDeleter(String deleter) { this.deleter = deleter; }

    public MailDetailsDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

}
