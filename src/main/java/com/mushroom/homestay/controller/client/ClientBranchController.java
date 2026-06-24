package com.mushroom.homestay.controller.client;

import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.service.IBranchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client/branches")
@RequiredArgsConstructor
@Tag(name = "Client Branch Information", description = "Public endpoints for branch information")
public class ClientBranchController {

    private final IBranchService branchService;

    @GetMapping("/{id}")
    @Operation(summary = "Get branch details", description = "Get detailed information about a specific branch")
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(
            @Parameter(description = "Branch ID") @PathVariable Long id) {
        BranchResponse branch = branchService.getBranchById(id);
        return ResponseEntity.ok(ApiResponse.success("Branch details retrieved successfully", branch));
    }

    @GetMapping
    @Operation(summary = "Get all active branches", description = "Retrieve all active branch locations")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getAllActiveBranches() {
        List<BranchResponse> branches = branchService.getAllActiveBranches();
        return ResponseEntity.ok(ApiResponse.success("Active branches retrieved successfully", branches));
    }

    @GetMapping("/by-city")
    @Operation(summary = "Get branches by city", description = "Find branches in a specific city")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByCity(
            @Parameter(description = "City name") @RequestParam String city) {
        List<BranchResponse> branches = branchService.getBranchesByCity(city);
        return ResponseEntity.ok(ApiResponse.success("Branches by city retrieved successfully", branches));
    }

    @GetMapping("/by-province")
    @Operation(summary = "Get branches by province", description = "Find branches in a specific province")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesByProvince(
            @Parameter(description = "Province name") @RequestParam String province) {
        List<BranchResponse> branches = branchService.getBranchesByProvince(province);
        return ResponseEntity.ok(ApiResponse.success("Branches by province retrieved successfully", branches));
    }

    @GetMapping("/with-available-rooms")
    @Operation(summary = "Get branches with available rooms", description = "Find branches that currently have available rooms")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getBranchesWithAvailableRooms() {
        List<BranchResponse> branches = branchService.getBranchesWithAvailableRooms();
        return ResponseEntity.ok(ApiResponse.success("Branches with available rooms retrieved successfully", branches));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby branches", description = "Find branches within a specified radius from your location")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getNearbyBranches(
            @Parameter(description = "Your latitude") @RequestParam Double latitude,
            @Parameter(description = "Your longitude") @RequestParam Double longitude,
            @Parameter(description = "Search radius in kilometers") @RequestParam(defaultValue = "10.0") Double radiusKm) {
        List<BranchResponse> branches = branchService.getBranchesWithinRadius(latitude, longitude, radiusKm);
        return ResponseEntity.ok(ApiResponse.success("Nearby branches found successfully", branches));
    }
}