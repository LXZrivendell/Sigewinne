package com.ecommerce.model;

import java.sql.Timestamp;

public class Comment {
    private Integer id;
    private Integer productId;
    private Integer userId;
    private String nickname;
    private String content;
    private Boolean isAnonymous;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    private String username; // 用于显示注册用户名
    private String productName; // 用于显示商品名

    public Comment() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Boolean getIsAnonymous() { return isAnonymous; }
    public void setIsAnonymous(Boolean isAnonymous) { this.isAnonymous = isAnonymous; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public String getDisplayName() {
        if (isAnonymous != null && isAnonymous) {
            return nickname;
        }
        return username != null ? username : nickname;
    }
}
