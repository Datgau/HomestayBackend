# Branch Address Feature Implementation Summary

## Overview
Added comprehensive branch management functionality to the Mushroom Homestay system, allowing rooms to be organized by branch locations and enabling location-based room searches.

## Database Changes

### New Table: `branches`
- **Primary Key**: `id` (BIGSERIAL)
- **Core Fields**:
  - `name` (VARCHAR 100) - Branch name
  - `address` (VARCHAR 255) - Street address
  - `city` (VARCHAR 100) - City name
  - `province` (VARCHAR 100) - Province/state
  - `postal_code` (VARCHAR 20) - Postal/ZIP code
  - `country` (VARCHAR 50) - Country name
  - `phone_number` (VARCHAR 20) - Contact phone
  - `email` (VARCHAR 100) - Contact email
  - `description` (TEXT) - Branch description
  - `latitude` (DECIMAL 10,8) - GPS latitude
  - `longitude` (DECIMAL 11,8) - GPS longitude
  - `is_active` (BOOLEAN) - Active status
  - `manager_name` (VARCHAR 100) - Branch manager
  - `operating_hours` (VARCHAR 200) - Operating hours
  - `created_at` (TIMESTAMP) - Creation timestamp
  - `updated_at` (TIMESTAMP) - Last update timestamp

### Updated Table: `rooms`
- **Added Field**: `branch_id` (BIGINT) - Foreign key to branches table
- **Foreign Key Constraint**: `fk_rooms_branch` references `branches(id)`

### Database Indexes
- Performance indexes on branch location fields (city, province, country)
- Geospatial index on coordinates (latitude, longitude)
- Index on branch active status
- Index on room branch_id relationship

## Backend Implementation

### 1. Entity Layer
- **Branch.java**: Complete branch entity with JPA annotations
- **Room.java**: Updated with ManyToOne relationship to Branch

### 2. Repository Layer
- **IBranchRepository.java**: Comprehensive repository with:
  - CRUD operations
  - Location-based searches (city, province, country)
  - Keyword search across name, address, city, province
  - Geospatial queries (find branches within radius)
  - Active branch filtering
  - Branches with available rooms

- **IRoomRepository.java**: Enhanced with branch-related queries:
  - Find rooms by branch
  - Search available rooms by branch
  - Search rooms by location (city/province/address)
  - Branch-specific availability checks

### 3. Service Layer
- **IBranchService.java**: Service interface with all branch operations
- **BranchServiceImpl.java**: Complete implementation with:
  - Branch CRUD operations
  - Location-based searches
  - Geospatial queries
  - Business logic validation
  - Soft delete functionality

- **IRoomService.java**: Enhanced with branch methods
- **RoomServiceImpl.java**: Updated to handle branch relationships

### 4. DTO Layer
- **BranchRequest.java**: Request DTO with validation annotations
- **BranchResponse.java**: Response DTO with computed fields (totalRooms, availableRooms, fullAddress)
- **RoomRequest.java**: Updated with branchId field
- **RoomResponse.java**: Enhanced with branch information fields

### 5. Mapper Layer
- **BranchMapper.java**: Complete mapping between entity and DTOs
- **RoomMapper.java**: Updated to include branch information in responses

### 6. Controller Layer
- **AdminBranchController.java**: Full admin CRUD operations:
  - Create, read, update, delete branches
  - Search and filter branches
  - Location-based queries
  - Branch status management
  - Geospatial searches

- **ClientBranchController.java**: Public branch information:
  - View branch details
  - List active branches
  - Location-based searches
  - Find branches with available rooms
  - Nearby branch searches

- **ClientRoomController.java**: Enhanced with branch-based room searches:
  - Get rooms by branch
  - Search available rooms by branch
  - Search rooms by location

## API Endpoints

### Admin Branch Management (`/api/admin/branches`)
- `POST /` - Create new branch
- `GET /{id}` - Get branch by ID
- `PUT /{id}` - Update branch
- `DELETE /{id}` - Soft delete branch
- `GET /` - Get all branches (paginated)
- `GET /active` - Get active branches (paginated)
- `GET /search` - Search branches by keyword
- `PATCH /{id}/toggle-status` - Toggle branch active status
- `GET /by-city` - Get branches by city
- `GET /by-province` - Get branches by province
- `GET /with-available-rooms` - Get branches with available rooms
- `GET /nearby` - Find branches within radius
- `GET /by-manager` - Get branches by manager name

### Client Branch Information (`/api/client/branches`)
- `GET /{id}` - Get branch details
- `GET /` - Get all active branches
- `GET /by-city` - Find branches by city
- `GET /by-province` - Find branches by province
- `GET /with-available-rooms` - Find branches with available rooms
- `GET /nearby` - Find nearby branches

### Enhanced Room Endpoints (`/api/client/rooms`)
- `GET /branch/{branchId}` - Get rooms by branch
- `GET /search/branch/{branchId}` - Search available rooms by branch
- `GET /search/location` - Search rooms by location

## Key Features

### 1. Location-Based Search
- Search rooms by city, province, or address
- Find branches within specified radius using GPS coordinates
- Filter branches by location criteria

### 2. Branch Management
- Complete CRUD operations for branches
- Soft delete functionality (set inactive instead of delete)
- Branch status management (active/inactive)
- Manager assignment and contact information

### 3. Room-Branch Relationship
- Every room must belong to a branch
- Branch information included in room responses
- Branch-specific room searches and availability checks

### 4. Geospatial Capabilities
- Store GPS coordinates for branches
- Calculate distance between coordinates
- Find branches within specified radius

### 5. Performance Optimizations
- Database indexes on frequently queried fields
- Efficient pagination for large datasets
- Optimized queries for location-based searches

## Migration Script
- **database_migration_branch.sql**: Complete SQL script to:
  - Create branches table with indexes
  - Add branch_id to rooms table
  - Set up foreign key relationships
  - Insert sample branch data
  - Add performance indexes

## Sample Data
The migration script includes sample branches:
1. **Downtown Branch** - Ho Chi Minh City (24/7 operation)
2. **Beach Resort** - Da Nang (6 AM - 10 PM)
3. **Mountain View** - Da Lat (6 AM - 9 PM)

## Usage Examples

### Search Rooms by Location
```
GET /api/client/rooms/search/location?location=Ho Chi Minh&checkIn=2024-06-01&checkOut=2024-06-03&guests=2
```

### Find Nearby Branches
```
GET /api/client/branches/nearby?latitude=10.8231&longitude=106.6297&radiusKm=5
```

### Search Rooms by Branch
```
GET /api/client/rooms/search/branch/1?checkIn=2024-06-01&checkOut=2024-06-03&guests=2&minPrice=100&maxPrice=500
```

## Benefits
1. **Scalability**: Support for multiple branch locations
2. **Location Intelligence**: GPS-based searches and distance calculations
3. **Better Organization**: Rooms organized by physical locations
4. **Enhanced Search**: Location-based room discovery
5. **Management Efficiency**: Branch-specific administration
6. **User Experience**: Find accommodations by preferred location

## Next Steps
1. Run the database migration script
2. Test the API endpoints
3. Update frontend to utilize branch information
4. Add branch selection in room booking flow
5. Implement branch-specific reporting and analytics