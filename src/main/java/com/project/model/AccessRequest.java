package com.project.model;

import java.sql.Date;

public class AccessRequest {

    private int requestId;
    private int assetId;
    private int nomineeId;
    private Date requestDate;
    private String requestStatus;
    public AccessRequest() {}
    public AccessRequest(int requestId, int assetId, int nomineeId,
                         Date requestDate, String requestStatus) {
        this.requestId = requestId;
        this.assetId = assetId;
        this.nomineeId = nomineeId;
        this.requestDate = requestDate;
        this.requestStatus = requestStatus;
    }
    public AccessRequest(int assetId, int nomineeId,
                         Date requestDate, String requestStatus) {
        this.assetId = assetId;
        this.nomineeId = nomineeId;
        this.requestDate = requestDate;
        this.requestStatus = requestStatus;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getAssetId() {
        return assetId;
    }

    public void setAssetId(int assetId) {
        this.assetId = assetId;
    }

    public int getNomineeId() {
        return nomineeId;
    }

    public void setNomineeId(int nomineeId) {
        this.nomineeId = nomineeId;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }
    @Override
    public String toString() {
        return "AccessRequest{" +
                "requestId=" + requestId +
                ", assetId=" + assetId +
                ", nomineeId=" + nomineeId +
                ", requestDate=" + requestDate +
                ", requestStatus='" + requestStatus + '\'' +
                '}';
    }
}
