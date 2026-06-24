package com.mushroom.homestay.repository;

import com.mushroom.homestay.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IBranchRepository extends JpaRepository<Branch, Long> {

    // Find active branches
    List<Branch> findByIsActiveTrue();
    
    Page<Branch> findByIsActiveTrue(Pageable pageable);

    // Find by location
    List<Branch> findByCityContainingIgnoreCaseAndIsActiveTrue(String city);
    
    List<Branch> findByProvinceContainingIgnoreCaseAndIsActiveTrue(String province);
    
    List<Branch> findByCountryContainingIgnoreCaseAndIsActiveTrue(String country);

    // Search by name or address
    @Query("SELECT b FROM Branch b WHERE " +
           "(LOWER(b.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.city) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.province) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "b.isActive = true")
    Page<Branch> searchBranches(@Param("keyword") String keyword, Pageable pageable);

    // Find branches with available rooms
    @Query("SELECT DISTINCT b FROM Branch b " +
           "JOIN b.rooms r " +
           "WHERE r.status = 'AVAILABLE' AND b.isActive = true")
    List<Branch> findBranchesWithAvailableRooms();

    // Find branches by coordinates (within radius)
    @Query("SELECT b FROM Branch b WHERE " +
           "b.isActive = true AND " +
           "b.latitude IS NOT NULL AND b.longitude IS NOT NULL AND " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(b.latitude)) * " +
           "cos(radians(b.longitude) - radians(:lng)) + " +
           "sin(radians(:lat)) * sin(radians(b.latitude)))) <= :radius")
    List<Branch> findBranchesWithinRadius(@Param("lat") Double latitude, 
                                         @Param("lng") Double longitude, 
                                         @Param("radius") Double radiusKm);

    // Check if branch exists by name and address
    boolean existsByNameAndAddressAndIsActiveTrue(String name, String address);

    // Find by manager
    List<Branch> findByManagerNameContainingIgnoreCaseAndIsActiveTrue(String managerName);
}