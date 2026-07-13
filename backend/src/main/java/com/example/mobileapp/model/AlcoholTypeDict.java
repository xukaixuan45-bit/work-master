package com.example.mobileapp.model;


import jakarta.persistence.*;

@Entity
@Table(name = "alcohol_type_dict")
public class AlcoholTypeDict {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "type_name", nullable = false, unique = true)
    private String typeName;
    
    @Column(name = "type_category")
    private String typeCategory;
    
    @Column(name = "alcohol_content_range")
    private String alcoholContentRange;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    // 构造函数
    public AlcoholTypeDict() {}
    
    public AlcoholTypeDict(String typeName, String typeCategory, String alcoholContentRange, Integer sortOrder) {
        this.typeName = typeName;
        this.typeCategory = typeCategory;
        this.alcoholContentRange = alcoholContentRange;
        this.sortOrder = sortOrder;
        this.isActive = true;
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    
    public String getTypeCategory() { return typeCategory; }
    public void setTypeCategory(String typeCategory) { this.typeCategory = typeCategory; }
    
    public String getAlcoholContentRange() { return alcoholContentRange; }
    public void setAlcoholContentRange(String alcoholContentRange) { this.alcoholContentRange = alcoholContentRange; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    
    @Override
    public String toString() {
        return "AlcoholTypeDict{" +
                "id=" + id +
                ", typeName='" + typeName + '\'' +
                ", typeCategory='" + typeCategory + '\'' +
                ", alcoholContentRange='" + alcoholContentRange + '\'' +
                ", isActive=" + isActive +
                ", sortOrder=" + sortOrder +
                '}';
    }
}