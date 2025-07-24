package com.google.training.appdev.services.gcp.domain;

public class Textbook {
    private String id;
    private String title;
    private String subject;
    private String[] authors;
    private String publisher;
    private int publicationYear;
    private String description;

    public Textbook() {}

    public Textbook(String id, String title, String subject, String[] authors, String publisher, int publicationYear, String description) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.authors = authors;
        this.publisher = publisher;
        this.publicationYear = publicationYear;
        this.description = description;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public String[] getAuthors() { return authors; }
    public String getPublisher() { return publisher; }
    public int getPublicationYear() { return publicationYear; }
    public String getDescription() { return description; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setAuthors(String[] authors) { this.authors = authors; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }
    public void setDescription(String description) { this.description = description; }
}