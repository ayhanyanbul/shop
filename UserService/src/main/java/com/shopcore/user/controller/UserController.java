package com.shopcore.user.controller;

import com.shopcore.common.api.ApiResponse;
import com.shopcore.common.api.PageData;
import com.shopcore.common.api.PaginationRequest;
import com.shopcore.user.dto.*;
import com.shopcore.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserRequest request){
        UserResponse created = userService.createUser(request);
        return ResponseEntity.status(CREATED).body(ApiResponse.created(created));
    }

    @PostMapping("/list")
    public ResponseEntity<ApiResponse<PageData<UserResponse>>> getAllUsers(@Valid @RequestBody UserListRequest request){
        Pageable pageable = PaginationRequest.toPageable(request.pagination(), Sort.by("id"));
        PageData<UserResponse> users = PageData.from(userService.getAllUsers(pageable));
        return ResponseEntity.ok(ApiResponse.ok("user.userListed", users));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(@Valid @RequestBody UserUpdateRequest request){
        UserResponse updated = userService.updateUser(request);
        return ResponseEntity.ok(ApiResponse.ok("user.userUpdated", updated));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@Valid @RequestBody UserIdRequest request){
        UserResponse user = userService.getUser(request.id());
        return  ResponseEntity.ok(ApiResponse.ok("user.userFound", user));
    }

    @PostMapping("/delete")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@Valid @RequestBody UserIdRequest request){
        userService.deleteUser(request.id());
        return ResponseEntity.ok(ApiResponse.ok("user.userDeleted", null));
    }
}
