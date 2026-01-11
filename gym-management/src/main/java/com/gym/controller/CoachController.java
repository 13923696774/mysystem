package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CoachDTO;
import com.gym.entity.Coach;
import com.gym.service.CoachService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coaches")
@Tag(name = "教练管理", description = "教练管理接口")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_STAFF')")
public class CoachController {
    
    @Autowired
    private CoachService coachService;
    
    @Operation(summary = "获取教练列表", description = "获取所有教练，支持分页和按姓名搜索")
    @GetMapping
    public ResponseEntity<Page<Coach>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "教练姓名") @RequestParam(required = false) String name) {
        
        Page<Coach> page = coachService.list(pageNum, pageSize, name);
        return ResponseEntity.ok(page);
    }
    
    @Operation(summary = "添加教练", description = "添加新的教练")
    @PostMapping
    public ResponseEntity<Coach> add(@Validated @RequestBody CoachDTO coachDTO) {
        
        Coach coach = coachService.add(coachDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(coach);
    }
    
    @Operation(summary = "更新教练", description = "更新指定ID的教练信息")
    @PutMapping("/{id}")
    public ResponseEntity<Coach> update(
            @Parameter(description = "教练ID") @PathVariable Long id,
            @Validated @RequestBody CoachDTO coachDTO) {
        
        Coach coach = coachService.update(id, coachDTO);
        return ResponseEntity.ok(coach);
    }
    
    @Operation(summary = "删除教练", description = "删除指定ID的教练")
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> delete(@Parameter(description = "教练ID") @PathVariable Long id) {
        
        boolean result = coachService.delete(id);
        return ResponseEntity.ok(result);
    }
}