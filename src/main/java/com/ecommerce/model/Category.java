package com.ecommerce.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Category {
    private Integer id;
    private String name;
    private Integer parentId;
    private Integer level;
    private Integer sortOrder;
    private Timestamp createdAt;
    private List<Category> children;

    public Category() {
        this.children = new ArrayList<>();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<Category> getChildren() { return children; }
    public void setChildren(List<Category> children) { this.children = children; }
    
    public void addChild(Category child) {
        this.children.add(child);
    }
}
