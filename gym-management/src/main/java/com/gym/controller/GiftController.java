package com.gym.controller;

import com.gym.common.Result;
import com.gym.entity.Gift;
import com.gym.mapper.GiftMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/gifts")
@Tag(name = "礼品管理", description = "礼品管理接口（管理员）")
public class GiftController {
    
    @Autowired
    private GiftMapper giftMapper;
    
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "添加礼品", description = "管理员添加新礼品")
    public Result<Gift> addGift(@Validated @RequestBody Gift gift) {
        gift.setCreateTime(LocalDateTime.now());
        gift.setIsActive(1); // 默认上架
        
        int result = giftMapper.insert(gift);
        if (result > 0) {
            return Result.success(gift);
        } else {
            return Result.error("添加礼品失败");
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "编辑礼品", description = "管理员编辑礼品信息")
    public Result<Gift> updateGift(
            @Parameter(description = "礼品ID") @PathVariable Long id,
            @Validated @RequestBody Gift gift) {
        gift.setId(id);
        
        int result = giftMapper.updateById(gift);
        if (result > 0) {
            return Result.success(gift);
        } else {
            return Result.error("编辑礼品失败");
        }
    }
    
    @PutMapping("/status/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "上下架礼品", description = "管理员修改礼品上下架状态")
    public Result<String> updateGiftStatus(
            @Parameter(description = "礼品ID") @PathVariable Long id,
            @Parameter(description = "是否上架（1-上架，0-下架）") @RequestParam Integer isActive) {
        Gift gift = giftMapper.selectById(id);
        if (gift == null) {
            return Result.error("礼品不存在");
        }
        
        gift.setIsActive(isActive);
        int result = giftMapper.updateById(gift);
        
        if (result > 0) {
            String status = isActive == 1 ? "上架" : "下架";
            return Result.success("礼品" + status + "成功");
        } else {
            return Result.error("礼品状态更新失败");
        }
    }
    
    @PutMapping("/stock/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "调整库存", description = "管理员调整礼品库存")
    public Result<String> updateGiftStock(
            @Parameter(description = "礼品ID") @PathVariable Long id,
            @Parameter(description = "新库存数量") @RequestParam Integer stock) {
        Gift gift = giftMapper.selectById(id);
        if (gift == null) {
            return Result.error("礼品不存在");
        }
        
        gift.setStock(stock);
        int result = giftMapper.updateById(gift);
        
        if (result > 0) {
            return Result.success("库存调整成功");
        } else {
            return Result.error("库存调整失败");
        }
    }
    
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取礼品列表", description = "获取所有礼品列表")
    public Result<List<Gift>> getGiftList() {
        List<Gift> gifts = giftMapper.selectList(null);
        return Result.success(gifts);
    }
    
    @GetMapping("/available")
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取可兑换礼品", description = "获取上架且有库存的礼品列表")
    public Result<List<Gift>> getAvailableGifts() {
        List<Gift> gifts = giftMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Gift>()
                .eq("is_active", 1)
                .gt("stock", 0)
        );
        return Result.success(gifts);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER', 'ROLE_STAFF', 'ROLE_ADMIN')")
    @Operation(summary = "获取礼品详情", description = "获取指定礼品的详细信息")
    public Result<Gift> getGiftDetail(@Parameter(description = "礼品ID") @PathVariable Long id) {
        Gift gift = giftMapper.selectById(id);
        if (gift != null) {
            return Result.success(gift);
        } else {
            return Result.error("礼品不存在");
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "删除礼品", description = "管理员删除礼品")
    public Result<String> deleteGift(@Parameter(description = "礼品ID") @PathVariable Long id) {
        int result = giftMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除礼品成功");
        } else {
            return Result.error("删除礼品失败");
        }
    }
}