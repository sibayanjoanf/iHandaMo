package com.ihandamo.models;

public class GoBagItem {
    private int id;
    private String category;
    private String itemName;
    private boolean isPacked;
    private boolean isDefault;
    private String quantityNote;

    public GoBagItem() {}

    public GoBagItem(String category, String itemName, boolean isPacked,
                     boolean isDefault, String quantityNote) {
        this.category = category;
        this.itemName = itemName;
        this.isPacked = isPacked;
        this.isDefault = isDefault;
        this.quantityNote = quantityNote;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public boolean isPacked() { return isPacked; }
    public void setPacked(boolean packed) { isPacked = packed; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }

    public String getQuantityNote() { return quantityNote; }
    public void setQuantityNote(String quantityNote) { this.quantityNote = quantityNote; }
}