package com.mushroom.homestay.controller.admin;

import com.mushroom.homestay.dto.request.BranchRequest;
import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.service.IBranchService;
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
@PreAuthorize("hasRole('ADMIN')")
public class AdminBranchController {

    private final IBranchService branchService;

    @PostMapping
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(@Valid @RequestBody BranchRequest request) {
        BranchResponse branch = branchService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Branch created successfully", branch));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(@PathVariable Long id) {
        BranchResponse branch = branchService.getBranchById(id);
        return ResponseEntity.ok(ApiResponse.success("Branch retrieved successfully", branch));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranch(
            @PathVariable Long id,
            @Valid @RequestBody BranchRequest request) {
        BranchResponse branch = branchService.updateBranch(id, request);
        return ResponseEntity.ok(ApiResponse.success("Branch updated successfully", branch));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBranch(@PathVariable Long id) {
        branchService.deleteBranch(id);
        return ResponseEntity.ok(ApiResponse.success("Branch deleted successfully", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> getAllBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.getAllBranches(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Branches retrieved successfully", branches));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> getActiveBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.getActiveBranches(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Active branches retrieved successfully", branches));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<BranchResponse>>> searchBranches(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        PageResponse<BranchResponse> branches = branchService.searchBranches(keyword, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Branches search completed", branches));
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<BranchResponse>> toggleBranchStatus(@PathVariable Long id) {
        BranchResponse branch = branchService.toggleBranchStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Branch status toggled successfully", branch));
    }

    @GetMapping("/by-city")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByCity(@RequestParam String city) {
        List<BranchResponse> branches = branchService.getBranchesByCity(city);
        return ResponseEntity.ok(ApiResponse.success("Branches by city retrieved successfully", branches));
    }

    @GetMapping("/by-province")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByProvince(@RequestParam String province) {
        List<BranchResponse> branches = branchService.getBranchesByProvince(province);
        return ResponseEntity.ok(ApiResponse.success("Branches by province retrieved successfully", branches));
    }

    @GetMapping("/with-available-rooms")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesWithAvailableRooms() {
        List<BranchResponse> branches = branchService.getBranchesWithAvailableRooms();
        return ResponseEntity.ok(ApiResponse.success("Branches with available rooms retrieved successfully", branches));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getNearbyBranches(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10.0") Double radiusKm) {
        List<BranchResponse> branches = branchService.getBranchesWithinRadius(latitude, longitude, radiusKm);
        return ResponseEntity.ok(ApiResponse.success("Nearby branches retrieved successfully", branches));
    }

    @GetMapping("/by-manager")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByManager(@RequestParam String managerName) {
        List<BranchResponse> branches = branchService.getBranchesByManager(managerName);
        return ResponseEntity.ok(ApiResponse.success("Branches by manager retrieved successfully", branches));
    }
}