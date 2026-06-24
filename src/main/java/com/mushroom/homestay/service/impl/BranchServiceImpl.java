package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.BranchRequest;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.entity.Branch;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.BranchMapper;
import com.mushroom.homestay.repository.IBranchRepository;
import com.mushroom.homestay.service.IBranchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BranchServiceImpl implements IBranchService {

    private final IBranchRepository branchRepository;
    private final BranchMapper branchMapper;

    @Override
    public BranchResponse createBranch(BranchRequest request) {
        log.info("Creating new branch: {}", request.getName());
        
        // Check if branch with same name and address already exists
        if (branchRepository.existsByNameAndAddressAndIsActiveTrue(request.getName(), request.getAddress())) {
            throw new IllegalArgumentException("Branch with this name and address already exists");
        }
        
        Branch branch = branchMapper.toEntity(request);
        Branch savedBranch = branchRepository.save(branch);
        
        log.info("Branch created successfully with ID: {}", savedBranch.getId());
        return branchMapper.toResponse(savedBranch);
    }

    @Override
    @Transactional(readOnly = true)
    public BranchResponse getBranchById(Long id) {
        log.info("Fetching branch with ID: {}", id);
        
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + id));
        
        return branchMapper.toResponse(branch);
    }

    @Override
    public BranchResponse updateBranch(Long id, BranchRequest request) {
        log.info("Updating branch with ID: {}", id);
        
        Branch existingBranch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + id));
        
        // Check if another branch with same name and address exists (excluding current branch)
        boolean duplicateExists = branchRepository.findAll().stream()
                .anyMatch(branch -> !branch.getId().equals(id) &&
                         branch.getName().equals(request.getName()) &&
                         branch.getAddress().equals(request.getAddress()) &&
                         branch.getIsActive());
        
        if (duplicateExists) {
            throw new IllegalArgumentException("Another branch with this name and address already exists");
        }
        
        branchMapper.updateEntity(existingBranch, request);
        Branch updatedBranch = branchRepository.save(existingBranch);
        
        log.info("Branch updated successfully with ID: {}", updatedBranch.getId());
        return branchMapper.toResponse(updatedBranch);
    }

    @Override
    public void deleteBranch(Long id) {
        log.info("Deleting branch with ID: {}", id);
        
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + id));
        
        // Soft delete by setting isActive to false
        branch.setIsActive(false);
        branchRepository.save(branch);
        
        log.info("Branch soft deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BranchResponse> getAllBranches(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all branches - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Branch> branchPage = branchRepository.findAll(pageable);
        List<BranchResponse> branches = branchPage.getContent().stream()
                .map(branchMapper::toResponse)
                .toList();
        
        return PageResponse.<BranchResponse>builder()
                .content(branches)
                .page(branchPage.getNumber())
                .size(branchPage.getSize())
                .totalElements(branchPage.getTotalElements())
                .totalPages(branchPage.getTotalPages())
                .first(branchPage.isFirst())
                .last(branchPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BranchResponse> getActiveBranches(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching active branches - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Branch> branchPage = branchRepository.findByIsActiveTrue(pageable);
        List<BranchResponse> branches = branchPage.getContent().stream()
                .map(branchMapper::toResponse)
                .toList();
        
        return PageResponse.<BranchResponse>builder()
                .content(branches)
                .page(branchPage.getNumber())
                .size(branchPage.getSize())
                .totalElements(branchPage.getTotalElements())
                .totalPages(branchPage.getTotalPages())
                .first(branchPage.isFirst())
                .last(branchPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getAllActiveBranches() {
        log.info("Fetching all active branches");
        
        List<Branch> branches = branchRepository.findByIsActiveTrue();
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BranchResponse> searchBranches(String keyword, int page, int size, String sortBy, String sortDir) {
        log.info("Searching branches with keyword: {} - page: {}, size: {}", keyword, page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Branch> branchPage = branchRepository.searchBranches(keyword, pageable);
        List<BranchResponse> branches = branchPage.getContent().stream()
                .map(branchMapper::toResponse)
                .toList();
        
        return PageResponse.<BranchResponse>builder()
                .content(branches)
                .page(branchPage.getNumber())
                .size(branchPage.getSize())
                .totalElements(branchPage.getTotalElements())
                .totalPages(branchPage.getTotalPages())
                .first(branchPage.isFirst())
                .last(branchPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByCity(String city) {
        log.info("Fetching branches by city: {}", city);
        
        List<Branch> branches = branchRepository.findByCityContainingIgnoreCaseAndIsActiveTrue(city);
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByProvince(String province) {
        log.info("Fetching branches by province: {}", province);
        
        List<Branch> branches = branchRepository.findByProvinceContainingIgnoreCaseAndIsActiveTrue(province);
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByCountry(String country) {
        log.info("Fetching branches by country: {}", country);
        
        List<Branch> branches = branchRepository.findByCountryContainingIgnoreCaseAndIsActiveTrue(country);
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesWithAvailableRooms() {
        log.info("Fetching branches with available rooms");
        
        List<Branch> branches = branchRepository.findBranchesWithAvailableRooms();
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesWithinRadius(Double latitude, Double longitude, Double radiusKm) {
        log.info("Fetching branches within radius: {} km from coordinates: {}, {}", radiusKm, latitude, longitude);
        
        List<Branch> branches = branchRepository.findBranchesWithinRadius(latitude, longitude, radiusKm);
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }

    @Override
    public BranchResponse toggleBranchStatus(Long id) {
        log.info("Toggling status for branch with ID: {}", id);
        
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + id));
        
        branch.setIsActive(!branch.getIsActive());
        Branch updatedBranch = branchRepository.save(branch);
        
        log.info("Branch status toggled successfully. New status: {}", updatedBranch.getIsActive());
        return branchMapper.toResponse(updatedBranch);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndAddress(String name, String address) {
        return branchRepository.existsByNameAndAddressAndIsActiveTrue(name, address);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByManager(String managerName) {
        log.info("Fetching branches by manager: {}", managerName);
        
        List<Branch> branches = branchRepository.findByManagerNameContainingIgnoreCaseAndIsActiveTrue(managerName);
        return branches.stream()
                .map(branchMapper::toResponse)
                .toList();
    }
}