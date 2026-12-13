-- Database dummy data insertion script for Categories and Products only
-- Target Database: H2 / MySQL compatible

-- 1. Insert Categories (parent categories first, then subcategories)
-- Root categories (parent_category_id is NULL)
INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (1, 'Electronics', 'Electronic devices and accessories', TRUE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (2, 'Groceries', 'Daily grocery items and food products', TRUE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Subcategories (parent_category_id refers to root categories)
INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (3, 'Smartphones', 'Mobile phones and smartphones', TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (4, 'Laptops', 'Notebooks and portable computers', TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (5, 'Dairy & Eggs', 'Milk, cheese, butter, and eggs', TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO categories (id, name, description, active, parent_category_id, created_at, updated_at) 
VALUES (6, 'Fruits & Vegetables', 'Fresh fruits and organic vegetables', TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


-- 2. Insert Products (depends on categories)
INSERT INTO products (id, sku, barcode, name, description, brand, purchase_price, selling_price, discount, tax_percentage, unit, weight, image_url, status, category_id, created_at, updated_at) 
VALUES (1, 'SKU-PHN-001', '8901234567891', 'Galaxy S24 Ultra', 'Flagship Android smartphone with AI capabilities', 'Samsung', 950.00, 1199.99, 5.00, 18.00, 'PIECE', 0.23, 'https://example.com/images/s24ultra.jpg', 'ACTIVE', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO products (id, sku, barcode, name, description, brand, purchase_price, selling_price, discount, tax_percentage, unit, weight, image_url, status, category_id, created_at, updated_at) 
VALUES (2, 'SKU-LAP-002', '8901234567892', 'MacBook Pro 16', 'M3 Max chip, 32GB RAM, 1TB SSD', 'Apple', 2100.00, 2499.00, 0.00, 18.00, 'PIECE', 2.15, 'https://example.com/images/mbp16.jpg', 'ACTIVE', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO products (id, sku, barcode, name, description, brand, purchase_price, selling_price, discount, tax_percentage, unit, weight, image_url, status, category_id, created_at, updated_at) 
VALUES (3, 'SKU-DRY-003', '8901234567893', 'Organic Whole Milk 1L', 'Fresh pasteurized whole cow milk', 'FarmFresh', 1.20, 1.80, 0.00, 5.00, 'LITER', 1.05, 'https://example.com/images/milk.jpg', 'ACTIVE', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO products (id, sku, barcode, name, description, brand, purchase_price, selling_price, discount, tax_percentage, unit, weight, image_url, status, category_id, created_at, updated_at) 
VALUES (4, 'SKU-FRV-004', '8901234567894', 'Fresh Cavendish Bananas', 'Sweet and fresh yellow bananas', 'NatureBest', 0.80, 1.30, 10.00, 0.00, 'KG', 1.00, 'https://example.com/images/bananas.jpg', 'ACTIVE', 6, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
