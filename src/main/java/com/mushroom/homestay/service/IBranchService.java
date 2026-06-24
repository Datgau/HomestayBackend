package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.BranchRequest;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.dto.response.PageResponse;

import java.util.List;

public interface IBranchService {
    
    // CRUD operations
    BranchResponse createBranch(BranchRequest request);
    
    BranchResponse getBranchById(Long id);
    
    BranchResponse updateBranch(Long id, BranchRequest request);
    
    void deleteBranch(Long id);
    
    // List and search operations
    PageResponse<BranchResponse> getAllBranches(int page, int size, String sortBy, String sortDir);
    
    PageResponse<BranchResponse> getActiveBranches(int page, int size, String sortBy, String sortDir);
    
    List<BranchResponse> getAllActiveBranches();
    
    PageResponse<BranchResponse> searchBranches(String keyword, int page, int size, String sortBy, String sortDir);
    
    // Location-based operations
    List<BranchResponse> getBranchesByCity(String city);
    
    List<BranchResponse> getBranchesByProvince(String province);
    
    List<BranchResponse> getBranchesByCountry(String country);
    
    List<BranchResponse> getBranchesWithAvailableRooms();
    
    List<BranchResponse> getBranchesWithinRadius(Double latitude, Double longitude, Double radiusKm);
    
    // Management operations
    BranchResponse toggleBranchStatus(Long id);
    
    boolean existsByNameAndAddress(String name, String address);
    
    List<BranchResponse> getBranchesByManager(String managerName);
}