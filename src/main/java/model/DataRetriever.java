package model;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    public List<Category> getAllCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT id, name FROM product_category ORDER BY id";

        try (Connection conn = (Connection) DBConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Category c = new Category(
                        rs.getInt("id"),
                        rs.getString("name")
                );
                categories.add(c);
            }
        }

        return categories;
    }

    public List<Product> getProductList(int page, int size) throws SQLException {

        List<Product> products = new ArrayList<>();
        int offset = (page - 1) * size;

        String sql = """
                SELECT p.id, p.name, p.price, p.creation_datetime,
                       c.id AS cat_id, c.name AS cat_name
                FROM product p
                LEFT JOIN product_category c ON p.category_id = c.id
                ORDER BY p.id
                LIMIT ? OFFSET ?
                """;

        try (Connection conn = (Connection) DBConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Category cat = null;
                    if (rs.getObject("cat_id") != null) {
                        cat = new Category(
                                rs.getInt("cat_id"),
                                rs.getString("cat_name")
                        );
                    }

                    Product p = new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getTimestamp("creation_datetime").toInstant(),
                            cat
                    );

                    products.add(p);
                }
            }
        }

        return products;
    }

    public List<Product> getProductsByCriteria(
            String productName,
            String categoryName,
            Instant creationMin,
            Instant creationMax
    ) throws SQLException {

        return getProductsByCriteria(productName, categoryName, creationMin, creationMax, -1, -1);
    }

    public List<Product> getProductsByCriteria(
            String productName,
            String categoryName,
            Instant creationMin,
            Instant creationMax,
            int page,
            int size
    ) throws SQLException {

        List<Product> products = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT p.id, p.name, p.price, p.creation_datetime,
                       c.id AS cat_id, c.name AS cat_name
                FROM product p
                LEFT JOIN product_category c ON p.category_id = c.id
                WHERE 1=1
                """);

        List<Object> params = new ArrayList<>();

        if (productName != null && !productName.isBlank()) {
            sql.append(" AND p.name ILIKE ? ");
            params.add("%" + productName + "%");
        }

        if (categoryName != null && !categoryName.isBlank()) {
            sql.append(" AND c.name ILIKE ? ");
            params.add("%" + categoryName + "%");
        }

        if (creationMin != null) {
            sql.append(" AND p.creation_datetime >= ? ");
            params.add(Timestamp.from(creationMin));
        }

        if (creationMax != null) {
            sql.append(" AND p.creation_datetime <= ? ");
            params.add(Timestamp.from(creationMax));
        }

        sql.append(" ORDER BY p.id ");

        boolean paginate = page > 0 && size > 0;
        if (paginate) {
            sql.append(" LIMIT ? OFFSET ? ");
        }

        try (Connection conn = (Connection) DBConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            for (Object param : params) {
                if (param instanceof String) ps.setString(index++, (String) param);
                else if (param instanceof Timestamp) ps.setTimestamp(index++, (Timestamp) param);
            }

            if (paginate) {
                ps.setInt(index++, size);
                ps.setInt(index++, (page - 1) * size);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Category cat = null;
                    if (rs.getObject("cat_id") != null) {
                        cat = new Category(
                                rs.getInt("cat_id"),
                                rs.getString("cat_name")
                        );
                    }

                    Product p = new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getTimestamp("creation_datetime").toInstant(),
                            cat
                    );

                    products.add(p);
                }
            }
        }

        return products;
    }
}
