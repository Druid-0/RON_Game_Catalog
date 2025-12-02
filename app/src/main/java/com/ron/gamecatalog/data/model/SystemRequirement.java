package com.ron.gamecatalog.data.model;

import com.google.gson.annotations.SerializedName;

public class SystemRequirement {
    @SerializedName("id")
    private int id;

    @SerializedName("game_id")
    private int gameId;

    @SerializedName("requirement_type")
    private String requirementType; // "minimum" or "recommended"

    @SerializedName("cpu")
    private String cpu;

    @SerializedName("gpu")
    private String gpu;

    @SerializedName("ram_gb")
    private int ramGb;

    @SerializedName("storage_gb")
    private int storageGb;

    @SerializedName("os")
    private String os;

    @SerializedName("directx")
    private String directx;

    public SystemRequirement() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public String getRequirementType() { return requirementType; }
    public void setRequirementType(String requirementType) { this.requirementType = requirementType; }

    public String getCpu() { return cpu; }
    public void setCpu(String cpu) { this.cpu = cpu; }

    public String getGpu() { return gpu; }
    public void setGpu(String gpu) { this.gpu = gpu; }

    public int getRamGb() { return ramGb; }
    public void setRamGb(int ramGb) { this.ramGb = ramGb; }

    public int getStorageGb() { return storageGb; }
    public void setStorageGb(int storageGb) { this.storageGb = storageGb; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public String getDirectx() { return directx; }
    public void setDirectx(String directx) { this.directx = directx; }
}
