-- Crear tabla products basada en la entidad Product
CREATE TABLE IF NOT EXISTS products (
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    priority VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    timestamp BIGINT NOT NULL
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_priority ON products(priority);
CREATE INDEX idx_products_timestamp ON products(timestamp);

-- Insertar algunos datos de ejemplo
INSERT INTO products (name, status, quantity, priority, description, timestamp) VALUES
('Laptop Dell XPS 13', 'PENDING', 2, 'NORMAL', 'Laptop de alta gama para desarrollo', UNIX_TIMESTAMP()),
('Mouse Logitech MX Master', 'PROCESSING', 5, 'URGENT', 'Mouse inalámbrico premium', UNIX_TIMESTAMP()),
('Teclado Mecánico', 'COMPLETED', 3, 'NORMAL', 'Teclado mecánico con switches Cherry MX', UNIX_TIMESTAMP()),
('Monitor 4K', 'PENDING', 1, 'URGENT', 'Monitor 4K de 27 pulgadas', UNIX_TIMESTAMP()),
('SSD Samsung 1TB', 'PROCESSING', 10, 'NORMAL', 'Disco sólido de 1TB', UNIX_TIMESTAMP()); 