package com.td1jdbc;

import com.td1jdbc.model.Category;
import com.td1jdbc.model.Product;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DataRetriever {
    private final DBConnection dbConnection;

    public DataRetriever() {
        this.dbConnection = new DBConnection();
    }

    public List<Category> getAllCategories() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name FROM product_category ORDER BY id";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        }
        return categories;
    }

    public List<Product> getProductList(int page, int size) throws SQLException {
        return getProductsByCriteria(null, null, null, null, page, size);
    }

    public List<Product> getProductsByCriteria(String productName, String categoryName,
                                               Instant creationMin, Instant creationMax) throws SQLException {
        return getProductsByCriteria(productName, categoryName, creationMin, creationMax, 0, 0);
    }

    public List<Product> getProductsByCriteria(String productName, String categoryName,
                                               Instant creationMin, Instant creationMax,
                                               int page, int size) throws SQLException {

        StringBuilder sql = new StringBuilder("""
            SELECT p.id, p.name, p.price, p.creation_datetime,
                   STRING_AGG(pc.name, ', ' ORDER BY pc.name) AS categories
            FROM product p
            LEFT JOIN product_category pc ON p.id = pc.product_id
            WHERE 1 = 1
            """);

        List<Object> params = new ArrayList<>();

        if (productName != null && !productName.isBlank()) {
            sql.append(" AND p.name ILIKE ?");
            params.add("%" + productName + "%");
        }
        if (categoryName != null && !categoryName.isBlank()) {
            sql.append(" AND EXISTS (SELECT 1 FROM product_category pc2 WHERE pc2.product_id = p.id AND pc2.name ILIKE ?)");
            params.add("%" + categoryName + "%");
        }
        if (creationMin != null) {
            sql.append(" AND p.creation_datetime >= ?");
            params.add(Timestamp.from(creationMin));
        }
        if (creationMax != null) {
            sql.append(" AND p.creation_datetime <= ?");
            params.add(Timestamp.from(creationMax));
        }

        sql.append(" GROUP BY p.id ORDER BY p.id");

        if (page > 0 && size > 0) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(size);
            params.add((page - 1) * size);
        }

        List<Product> products = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String cats = rs.getString("categories");
                    List<String> categoryList = cats != null ?
                            Arrays.asList(cats.split(", ")) : Collections.emptyList();

                    products.add(new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getTimestamp("creation_datetime").toInstant(),
                            categoryList
                    ));
                }
            }
        }
        return products;
    }
}
