package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.ScheduleDTO;
import com.gym.entity.Schedule;
import com.gym.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@Tag(name = "排班管理", description = "排班管理接口")
public class ScheduleController {
    

    // 管理接口（需要ADMIN或STAFF权限）
    @RestController
    @RequestMapping("/api/admin/schedules")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_STAFF')")
    @Tag(name = "管理员排班管理", description = "管理员和员工排班管理接口")
    public static class AdminScheduleController {
        
        @Autowired
        private ScheduleService scheduleService;
        
        @Operation(summary = "获取排班列表", description = "获取所有排班，支持分页和按日期筛选")
        @GetMapping
        public ResponseEntity<Page<Schedule>> list(
                @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
                @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int pageSize,
                @Parameter(description = "日期") @RequestParam(required = false) LocalDate date) {
            
            Page<Schedule> page = scheduleService.list(pageNum, pageSize, date);
            return ResponseEntity.ok(page);
        }
        
        @Operation(summary = "添加排班", description = "添加新的排班")
        @PostMapping
        public ResponseEntity<Schedule> add(@Validated @RequestBody ScheduleDTO scheduleDTO) {
            
            Schedule schedule = scheduleService.add(scheduleDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
        }
        
        @Operation(summary = "更新排班", description = "更新指定ID的排班信息")
        @PutMapping("/{id}")
        public ResponseEntity<Schedule> update(
                @Parameter(description = "排班ID") @PathVariable Long id,
                @Validated @RequestBody ScheduleDTO scheduleDTO) {
            
            Schedule schedule = scheduleService.update(id, scheduleDTO);
            return ResponseEntity.ok(schedule);
        }
        
        @Operation(summary = "删除排班", description = "删除指定ID的排班")
        @DeleteMapping("/{id}")
        public ResponseEntity<Boolean> delete(@Parameter(description = "排班ID") @PathVariable Long id) {
            
            boolean result = scheduleService.delete(id);
            return ResponseEntity.ok(result);
        }
    }
    
    // 会员查看接口（需要MEMBER、ADMIN或STAFF权限）
    @RestController
    @RequestMapping("/api/member/schedules")
    @PreAuthorize("hasAnyAuthority('ROLE_MEMBER','ROLE_ADMIN','ROLE_STAFF')")
    @Tag(name = "会员排班查看", description = "会员查看可预约排班接口")
    public static class MemberScheduleController {
        
        @Autowired
        private ScheduleService scheduleService;
        
        @Operation(summary = "查看可预约排班", description = "会员查看可预约的排班，支持分页和按日期筛选")
        @GetMapping
        public ResponseEntity<Page<Schedule>> list(
                @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
                @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int pageSize,
                @Parameter(description = "日期") @RequestParam(required = false) LocalDate date) {
            
            Page<Schedule> page = scheduleService.memberList(pageNum, pageSize, date);
            return ResponseEntity.ok(page);
        }
    }
}