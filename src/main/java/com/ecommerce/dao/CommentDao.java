package com.ecommerce.dao;

import com.ecommerce.model.Comment;
import com.ecommerce.utils.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDao {
    
    public List<Comment> findByProductId(Integer productId, int limit, int offset) {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT c.*, u.username, p.name as product_name FROM comments c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "INNER JOIN products p ON c.product_id = p.id " +
                     "WHERE c.product_id = ? ORDER BY c.created_at DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    comments.add(mapResultSetToComment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comments;
    }
    
    public List<Comment> findAll() {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT c.*, u.username, p.name as product_name FROM comments c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "INNER JOIN products p ON c.product_id = p.id " +
                     "ORDER BY c.created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                comments.add(mapResultSetToComment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comments;
    }
    
    public Comment findById(Integer id) {
        String sql = "SELECT c.*, u.username, p.name as product_name FROM comments c " +
                     "LEFT JOIN users u ON c.user_id = u.id " +
                     "INNER JOIN products p ON c.product_id = p.id " +
                     "WHERE c.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToComment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean insert(Comment comment) {
        String sql = "INSERT INTO comments (product_id, user_id, nickname, content, is_anonymous) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, comment.getProductId());
            if (comment.getUserId() != null) {
                pstmt.setInt(2, comment.getUserId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            pstmt.setString(3, comment.getNickname());
            pstmt.setString(4, comment.getContent());
            pstmt.setBoolean(5, comment.getIsAnonymous());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean update(Comment comment) {
        String sql = "UPDATE comments SET content = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, comment.getContent());
            pstmt.setInt(2, comment.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean delete(Integer id) {
        String sql = "DELETE FROM comments WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public int countByProductId(Integer productId) {
        String sql = "SELECT COUNT(*) FROM comments WHERE product_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private Comment mapResultSetToComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getInt("id"));
        comment.setProductId(rs.getInt("product_id"));
        comment.setUserId(rs.getObject("user_id") != null ? rs.getInt("user_id") : null);
        comment.setNickname(rs.getString("nickname"));
        comment.setContent(rs.getString("content"));
        comment.setIsAnonymous(rs.getBoolean("is_anonymous"));
        comment.setCreatedAt(rs.getTimestamp("created_at"));
        comment.setUpdatedAt(rs.getTimestamp("updated_at"));
        comment.setUsername(rs.getString("username"));
        comment.setProductName(rs.getString("product_name"));
        return comment;
    }
}
