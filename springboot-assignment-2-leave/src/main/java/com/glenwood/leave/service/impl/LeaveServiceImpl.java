package com.glenwood.leave.service.impl;

import com.glenwood.leave.dto.LeaveRequest;
import com.glenwood.leave.dto.LeaveResponse;
import com.glenwood.leave.entity.Leave;
import com.glenwood.leave.entity.LeaveStatus;
import com.glenwood.leave.exception.InvalidLeaveOperationException;
import com.glenwood.leave.exception.ResourceNotFoundException;
import com.glenwood.leave.repository.LeaveRepository;
import com.glenwood.leave.service.LeaveService;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;

    public LeaveServiceImpl(LeaveRepository leaveRepository) {
        this.leaveRepository = leaveRepository;
    }

    @Override
    public LeaveResponse applyForLeave(LeaveRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidLeaveOperationException("Leave start date cannot be after end date");
        }

        List<Leave> existingLeaves = leaveRepository.findByEmployeeId(request.getEmployeeId());
        
        boolean hasOverlap = existingLeaves.stream()
                .filter(l -> l.getStatus() == LeaveStatus.APPROVED || l.getStatus() == LeaveStatus.PENDING)
                .anyMatch(l -> 
                    (request.getStartDate().isBefore(l.getEndDate().plusDays(1)) && 
                     request.getEndDate().isAfter(l.getStartDate().minusDays(1)))
                );

        if (hasOverlap) {
            throw new InvalidLeaveOperationException("Employee cannot apply for overlapping leave");
        }

        Leave leave = new Leave();
        leave.setEmployeeId(request.getEmployeeId());
        leave.setEmployeeName(request.getEmployeeName());
        leave.setLeaveType(request.getLeaveType());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus(LeaveStatus.PENDING);

        Leave savedLeave = leaveRepository.save(leave);
        return mapToResponse(savedLeave);
    }

    @Override
    public List<LeaveResponse> getAllLeaves() {
        return leaveRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LeaveResponse> getLeavesByEmployee(Long employeeId) {
        List<Leave> leaves = leaveRepository.findByEmployeeId(employeeId);
        if (leaves.isEmpty()) {
            throw new ResourceNotFoundException("No leave requests found for employee ID: " + employeeId);
        }
        return leaves.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public LeaveResponse approveLeave(Long leaveId) {
        Leave leave = getLeaveById(leaveId);

        if (leave.getStatus() == LeaveStatus.APPROVED) {
            throw new InvalidLeaveOperationException("Cannot approve an already approved leave");
        }
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new InvalidLeaveOperationException("Cancelled leave should not be approved");
        }

        leave.setStatus(LeaveStatus.APPROVED);
        return mapToResponse(leaveRepository.save(leave));
    }

    @Override
    public LeaveResponse rejectLeave(Long leaveId) {
        Leave leave = getLeaveById(leaveId);

        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new InvalidLeaveOperationException("Cannot reject an already rejected leave");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        return mapToResponse(leaveRepository.save(leave));
    }

    @Override
    public LeaveResponse cancelLeave(Long leaveId) {
        Leave leave = getLeaveById(leaveId);

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new InvalidLeaveOperationException("Only pending leaves can be cancelled");
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        return mapToResponse(leaveRepository.save(leave));
    }

    private Leave getLeaveById(Long leaveId) {
        return leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + leaveId));
    }

    private LeaveResponse mapToResponse(Leave leave) {
        LeaveResponse response = new LeaveResponse();
        response.setLeaveId(leave.getLeaveId());
        response.setEmployeeId(leave.getEmployeeId());
        response.setEmployeeName(leave.getEmployeeName());
        response.setLeaveType(leave.getLeaveType());
        response.setStartDate(leave.getStartDate());
        response.setEndDate(leave.getEndDate());
        response.setReason(leave.getReason());
        response.setStatus(leave.getStatus());
        return response;
    }
}
