-- Database Migration Script for Branch Feature
-- This script adds the branches table and updates the rooms table to include branch relationship

-- Create branches table
CREATE TABLE IF NOT EXISTS branches (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100),
    province VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(50),
    phone_number VARCHAR(20),
    email VARCHAR(100),
    description TEXT,
    latitude DECIMAL(10,8),
    longitude DECIMAL(11,8),
    is_active BOOLEAN DEFAULT TRUE,
    manager_name VARCHAR(100),
    operating_hours VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_branches_is_active ON branches(is_active);
CREATE INDEX IF NOT EXISTS idx_branches_city ON branches(city);
CREATE INDEX IF NOT EXISTS idx_branches_province ON branches(province);
CREATE INDEX IF NOT EXISTS idx_branches_country ON branches(country);
CREATE INDEX IF NOT EXISTS idx_branches_coordinates ON branches(latitude, longitude);
CREATE INDEX IF NOT EXISTS idx_branches_name_address ON branches(name, address);

-- Add branch_id column to rooms table
ALTER TABLE rooms ADD COLUMN IF NOT EXISTS branch_id BIGINT;

-- Add foreign key constraint
ALTER TABLE rooms ADD CONSTRAINT IF NOT EXISTS fk_rooms_branch 
    FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE RESTRICT;

-- Create index for better performance
CREATE INDEX IF NOT EXISTS idx_rooms_branch_id ON rooms(branch_id);

-- Insert sample branches (optional - for testing)
INSERT INTO branches (name, address, city, province, country, phone_number, email, description, is_active, manager_name, operating_hours)
VALUES 
    ('Mushroom Homestay - Downtown', '123 Main Street', 'Ho Chi Minh City', 'Ho Chi Minh', 'Vietnam', '+84-28-1234567', 'downtown@mushroom.com', 'Our flagship location in the heart of the city', TRUE, 'Nguyen Van A', '24/7'),
    ('Mushroom Homestay - Beach Resort', '456 Beach Road', 'Da Nang', 'Da Nang', 'Vietnam', '+84-236-7654321', 'beach@mushroom.com', 'Beachfront location with ocean views', TRUE, 'Tran Thi B', '6:00 AM - 10:00 PM'),
    ('Mushroom Homestay - Mountain View', '789 Highland Avenue', 'Da Lat', 'Lam Dong', 'Vietnam', '+84-263-9876543', 'mountain@mushroom.com', 'Peaceful mountain retreat with fresh air', TRUE, 'Le Van C', '6:00 AM - 9:00 PM')
ON CONFLICT DO NOTHING;

-- Update existing rooms to assign them to the first branch (if any rooms exist without branch_id)
-- This is a temporary assignment - you should update this based on your actual data
UPDATE rooms 
SET branch_id = (SELECT id FROM branches ORDER BY id LIMIT 1)
WHERE branch_id IS NULL AND EXISTS (SELECT 1 FROM branches);

-- Make branch_id NOT NULL after assigning branches to existing rooms
-- Uncomment the following line after ensuring all rooms have been assigned to branches
-- ALTER TABLE rooms ALTER COLUMN branch_id SET NOT NULL;

-- Add check constraint to ensure branch_id is provided for new rooms
-- ALTER TABLE rooms ADD CONSTRAINT chk_rooms_branch_id CHECK (branch_id IS NOT NULL);

COMMENT ON TABLE branches IS 'Branch locations for the homestay business';
COMMENT ON COLUMN branches.latitude IS 'Latitude coordinate for mapping and distance calculations';
COMMENT ON COLUMN branches.longitude IS 'Longitude coordinate for mapping and distance calculations';
COMMENT ON COLUMN branches.is_active IS 'Whether the branch is currently active and accepting bookings';
COMMENT ON COLUMN rooms.branch_id IS 'Reference to the branch where this room is located';