package com.project.model;

import java.sql.Date;

public class Document {
    private int documentId;
    private int nomineeId;
    private String documentType;
    private String verificationStatus;
    private Date uploadDate;
    private String documentPath;

    public Document() {}

    public Document(int documentId, int nomineeId, String documentType, String verificationStatus, Date uploadDate, String documentPath) {
        this.documentId = documentId;
        this.nomineeId = nomineeId;
        this.documentType = documentType;
        this.verificationStatus = verificationStatus;
        this.uploadDate = uploadDate;
        this.documentPath = documentPath;
    }

    public Document(int nomineeId, String documentType, String verificationStatus, Date uploadDate, String documentPath) {
        this.nomineeId = nomineeId;
        this.documentType = documentType;
        this.verificationStatus = verificationStatus;
        this.uploadDate = uploadDate;
        this.documentPath = documentPath;
    }

    public int getDocumentId() { return documentId; }
    public void setDocumentId(int documentId) { this.documentId = documentId; }

    public int getNomineeId() { return nomineeId; }
    public void setNomineeId(int nomineeId) { this.nomineeId = nomineeId; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public Date getUploadDate() { return uploadDate; }
    public void setUploadDate(Date uploadDate) { this.uploadDate = uploadDate; }

    public String getDocumentPath() { return documentPath; }
    public void setDocumentPath(String documentPath) { this.documentPath = documentPath; }
}
