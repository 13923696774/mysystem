package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.Result;
import com.gym.dto.BuyCardDTO;
import com.gym.entity.MemberCard;
import com.gym.entity.User;
import com.gym.mapper.UserMapper;
import com.gym.service.MemberCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "会员卡管理接口")
public class MemberCardController {
    
    @Autowired
    private MemberCardService memberCardService;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 获取当前登录用户的ID
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String username = userDetails.getUsername();
        
        // 从数据库获取用户ID
        User user = userMapper.selectByUsername(username);
        return user.getId();
    }
    
    /**
     * 购买卡（会员权限）
     */
    @PostMapping("/api/member/cards/buy")
    @Operation(summary = "购买卡")
    @PreAuthorize("hasRole('MEMBER')")
    public Result<MemberCard> buyCard(@Validated @RequestBody BuyCardDTO buyCardDTO) {
        Long memberId = getCurrentUserId();
        MemberCard memberCard = memberCardService.buyCard(memberId, buyCardDTO.getCardTypeId());
        return Result.success(memberCard);
    }
    
    /**
     * 查看我的卡（会员权限）
     */
    @GetMapping("/api/member/cards")
    @Operation(summary = "查看我的卡")
    @PreAuthorize("hasRole('MEMBER')")
    public Result<List<MemberCard>> getMyCards() {
        Long memberId = getCurrentUserId();
        List<MemberCard> memberCards = memberCardService.getMemberCards(memberId);
        return Result.success(memberCards);
    }
    
    /**
     * 查看所有会员卡（员工权限，可分页）
     */
    @GetMapping("/api/staff/member-cards")
    @Operation(summary = "查看所有会员卡")
    @PreAuthorize("hasRole('STAFF')")
    public Result<Page<MemberCard>> getAllMemberCards(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MemberCard> memberCardPage = memberCardService.getAllMemberCards(page, size);
        return Result.success(memberCardPage);
    }
    
    /**
     * 查看卡详情
     */
    @GetMapping("/api/member/cards/{id}")
    @Operation(summary = "查看卡详情")
    public Result<MemberCard> getCardDetail(@PathVariable Long id) {
        MemberCard memberCard = memberCardService.getCardDetail(id);
        return Result.success(memberCard);
    }
}
