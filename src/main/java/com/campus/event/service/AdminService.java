package com.campus.event.service;

import com.campus.event.entity.Admin;

public interface AdminService {
    Admin loginAdmin(String username, String password);
}
