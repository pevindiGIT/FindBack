package com.findback.controller;

import com.findback.dto.ClaimResponse;
import com.findback.dto.OwnItemResponse;
import com.findback.dto.UserResponse;
import com.findback.security.AuthUser;
import com.findback.service.AuthService;
import com.findback.service.ClaimService;
import com.findback.service.ItemService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Everything here is scoped to the logged-in user: ids come from the token,
// never from the request.
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;

    public MeController(AuthService authService, ItemService itemService,
                        ClaimService claimService) {
        this.authService = authService;
        this.itemService = itemService;
        this.claimService = claimService;
    }

    @GetMapping
    public UserResponse profile(@AuthenticationPrincipal AuthUser user) {
        return authService.me(user.id());
    }

    @GetMapping("/items")
    public List<OwnItemResponse> items(@AuthenticationPrincipal AuthUser user) {
        return itemService.listOwn(user.id());
    }

    @GetMapping("/claims")
    public List<ClaimResponse> claims(@AuthenticationPrincipal AuthUser user) {
        return claimService.listOwn(user.id());
    }

    @GetMapping("/claims/{code}")
    public ClaimResponse claim(@AuthenticationPrincipal AuthUser user,
                               @PathVariable String code) {
        return claimService.getOwn(code, user.id());
    }
}
