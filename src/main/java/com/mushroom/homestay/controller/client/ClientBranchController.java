package com.mushroom.homestay.controller.client;

import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.service.IBranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client/branches")
@RequiredArgsConstructor
public class ClientBranchController {

    private final IBranchService branchService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(@PathVariable Long id) {
        BranchResponse branch = branchService.getBranchById(id);
        return ResponseEntity.ok(ApiResponse.success("Branch details retrieved successfully", branch));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getAllActiveBranches() {
        List<BranchResponse> branches = branchService.getAllActiveBranches();
        return ResponseEntity.ok(ApiResponse.success("Active branches retrieved successfully", branches));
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
        return ResponseEntity.ok(ApiResponse.success("Nearby branches found successfully", branches));
    }
}