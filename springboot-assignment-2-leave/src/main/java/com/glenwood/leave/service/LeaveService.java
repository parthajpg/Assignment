package com.glenwood.leave.service;

import com.glenwood.leave.dto.LeaveRequest;
import com.glenwood.leave.dto.LeaveResponse;

import java.util.List;

public interface LeaveService {
    LeaveResponse applyForLeave(LeaveRequest request);
    List<LeaveResponse> getAllLeaves();
    List<LeaveResponse> getLeavesByEmployee(Long employeeId);
    LeaveResponse approveLeave(Long leaveId);
    LeaveResponse rejectLeave(Long leaveId);
    LeaveResponse cancelLeave(Long leaveId);
}
