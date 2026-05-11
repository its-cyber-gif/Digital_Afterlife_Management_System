package com.project.model;

public class AssetNominee {
    private int id;
    private int assetId;
    private int nomineeId;

    public AssetNominee() {}
    
    public AssetNominee(int assetId, int nomineeId) {
        this.assetId = assetId;
        this.nomineeId = nomineeId;
    }
    
    public AssetNominee(int id, int assetId, int nomineeId) {
        this.id = id;
        this.assetId = assetId;
        this.nomineeId = nomineeId;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getAssetId() { return assetId; }
    public void setAssetId(int assetId) { this.assetId = assetId; }
    
    public int getNomineeId() { return nomineeId; }
    public void setNomineeId(int nomineeId) { this.nomineeId = nomineeId; }
}
