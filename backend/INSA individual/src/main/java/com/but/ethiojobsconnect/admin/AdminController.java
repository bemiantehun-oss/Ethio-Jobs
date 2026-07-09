package com.but.ethiojobsconnect.admin;

import com.but.ethiojobsconnect.admin.dto.AdminStatsResponse;
import com.but.ethiojobsconnect.common.dto.MessageResponse;
import com.but.ethiojobsconnect.user.dto.UserResponse;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.users();
    }

    @PutMapping("/users/{id}/approve")
    public UserResponse approve(@PathVariable Long id) {
        return adminService.approve(id);
    }

    @DeleteMapping("/users/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        adminService.delete(id);
        return new MessageResponse("User deleted");
    }

    @GetMapping("/stats")
    public AdminStatsResponse stats() {
        return adminService.stats();
    }
}
