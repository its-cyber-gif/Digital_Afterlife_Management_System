package com.project.model;


public class DigitalAsset {

    private int assetId;
    private int userId;
    private String assetType;
    private String providerName;
    private String status;
    private String file;
    private Integer unlockDelayDays;
    public DigitalAsset() {}
    public DigitalAsset(int assetId, int userId, String assetType,
                        String providerName, String status,
                        String file, Integer unlockDelayDays) {
        this.assetId = assetId;
        this.userId = userId;
        this.assetType = assetType;
        this.providerName = providerName;
        this.status = status;
        this.file = file;
        this.unlockDelayDays = unlockDelayDays;
    }
    public DigitalAsset(int userId, String assetType,
                        String providerName, String status,
                        String file, Integer unlockDelayDays) {
        this.userId = userId;
        this.assetType = assetType;
        this.providerName = providerName;
        this.status = status;
        this.file = file;
        this.unlockDelayDays = unlockDelayDays;
    }

    public int getAssetId() {
        return assetId;
    }

    public void setAssetId(int assetId) {
        this.assetId = assetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFile() {
        return file;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public Integer getUnlockDelayDays() {
        return unlockDelayDays;
    }

    public void setUnlockDelayDays(Integer unlockDelayDays) {
        this.unlockDelayDays = unlockDelayDays;
    }
    @Override
    public String toString() {
        return "DigitalAsset{" +
                "assetId=" + assetId +
                ", userId=" + userId +
                ", assetType='" + assetType + '\'' +
                ", providerName='" + providerName + '\'' +
                ", status='" + status + '\'' +
                ", unlockDelayDays=" + unlockDelayDays +
                '}';
    }
}