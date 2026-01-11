package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.CardTypeDTO;
import com.gym.entity.CardType;
import com.gym.service.CardTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/card-types")
@Tag(name = "卡类型管理接口")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_STAFF')")
public class CardTypeController {
    
    @Autowired
    private CardTypeService cardTypeService;
    
    @GetMapping
    @Operation(summary = "获取所有卡类型")
    public Result<List<CardType>> getAllCardTypes() {
        List<CardType> cardTypes = cardTypeService.listAll();
        return Result.success(cardTypes);
    }
    
    @PostMapping
    @Operation(summary = "添加卡类型")
    public Result<CardType> addCardType(@Validated @RequestBody CardTypeDTO cardTypeDTO) {
        CardType cardType = cardTypeService.add(cardTypeDTO);
        return Result.success(cardType);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新卡类型")
    public Result<CardType> updateCardType(@PathVariable Long id, @Validated @RequestBody CardTypeDTO cardTypeDTO) {
        CardType cardType = cardTypeService.update(id, cardTypeDTO);
        return Result.success(cardType);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除卡类型")
    public Result<Boolean> deleteCardType(@PathVariable Long id) {
        boolean result = cardTypeService.delete(id);
        return Result.success(result);
    }
}