package com.mushroom.homestay.controller.admin;

import com.mushroom.homestay.dto.request.BranchRequest;
import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.service.IBranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/branches")
@RequiredArgsConstructor
@Tag(name = "Admin Branch Management", description = "Admin endpoints for managing branches")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBranchController {

    private final IBranchService branchService;

    @PostMapping
    @Operation(summary = "Create new branch", description = "Create a new branch location")
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(@Valid @RequestBody BranchRequest request) {
        BranchResponse branch = branchService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Branch created successfully", branch));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get branch by ID", description = "Retrieve a specific branch by its ID")
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(
            @Parameter(description = "Branch ID") @PathVariable Long id) {
        BranchResponse branch = branchService.getBranchById(id);
        return ResponseEntity.ok(ApiResponse.success("Branch retrieved successfully", branch));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update branch", description = "Update an existing branch")
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranch(
            @Parameter(description = "Branch ID") @PathVariable Long id,
            @Valid @RequestBody BranchRequest request) {
        BranchResponse branch = branchService.updateBranch(id, request);
        return ResponseEntity.ok(ApiResponse.success("Branch updated successfully", branch));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete branch", description = "Soft delete a branch (set as inactive)")
    public ResponseEntity<ApiResponse<Void>> deleteBranch(
            @Parameter(description = "Branch ID") @PathVariable Long id) {
        branchService.deleteBranch(id);
        return ResponseEntity.ok(ApiResponse.success("Branch deleted successfully", null));
    }

    @GetMapping
    @Operation(summary = "Get all branches", description = "Retrieve all branches with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> getAllBranches(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.getAllBranches(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Branches retrieved successfully", branches));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active branches", description = "Retrieve only active branches with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> getActiveBranches(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.getActiveBranches(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Active branches retrieved successfully", branches));
    }

    @GetMapping("/search")
    @Operation(summary = "Search branches", description = "Search branches by keyword in name, address, city, or province")
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> searchBranches(
            @Parameter(description = "Search keyword") @RequestParam String keyword,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.searchBranches(keyword, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Branches search completed", branches));
    }

    @PatchMapping("/{id}/toggle-status")
    @Operation(summary = "Toggle branch status", description = "Toggle active/inactive status of a branch")
    public ResponseEntity<ApiResponse<BranchResponse>> toggleBranchStatus(
            @Parameter(description = "Branch ID") @PathVariable Long id) {
        BranchResponse branch = branchService.toggleBranchStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Branch status toggled successfully", branch));
    }

    @GetMapping("/by-city")
    @Operation(summary = "Get branches by city", description = "Retrieve branches in a specific city")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByCity(
            @Parameter(description = "City name") @RequestParam String city) {
        List<BranchResponse> branches = branchService.getBranchesByCity(city);
        return ResponseEntity.ok(ApiResponse.success("Branches by city retrieved successfully", branches));
    }

    @GetMapping("/by-province")
    @Operation(summary = "Get branches by province", description = "Retrieve branches in a specific province")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByProvince(
            @Parameter(description = "Province name") @RequestParam String province) {
        List<BranchResponse> branches = branchService.getBranchesByProvince(province);
        return ResponseEntity.ok(ApiResponse.success("Branches by province retrieved successfully", branches));
    }

    @GetMapping("/with-available-rooms")
    @Operation(summary = "Get branches with available rooms", description = "Retrieve branches that have available rooms")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesWithAvailableRooms() {
        List<BranchResponse> branches = branchService.getBranchesWithAvailableRooms();
        return ResponseEntity.ok(ApiResponse.success("Branches with available rooms retrieved successfully", branches));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get nearby branches", description = "Find branches within a specified radius from coordinates")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getNearbyBranches(
            @Parameter(description = "Latitude") @RequestParam Double latitude,
            @Parameter(description = "Longitude") @RequestParam Double longitude,
            @Parameter(description = "Radius in kilometers") @RequestParam(defaultValue = "10.0") Double radiusKm) {
        List<BranchResponse> branches = branchService.getBranchesWithinRadius(latitude, longitude, radiusKm);
        return ResponseEntity.ok(ApiResponse.success("Nearby branches retrieved successfully", branches));
    }

    @GetMapping("/by-manager")
    @Operation(summary = "Get branches by manager", description = "Retrieve branches managed by a specific person")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByManager(
            @Parameter(description = "Manager name") @RequestParam String managerName) {
        List<BranchResponse> branches = branchService.getBranchesByManager(managerName);
        return ResponseEntity.ok(ApiResponse.success("Branches by manager retrieved successfully", branches));
    }
}