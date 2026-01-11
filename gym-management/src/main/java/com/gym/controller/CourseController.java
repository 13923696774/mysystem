package com.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.dto.CourseDTO;
import com.gym.entity.Course;
import com.gym.service.CourseService;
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
@RequestMapping("/api/admin/courses")
@Tag(name = "课程管理", description = "课程管理接口")
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_STAFF')")
public class CourseController {
    
    @Autowired
    private CourseService courseService;
    
    @Operation(summary = "获取课程列表", description = "获取所有课程，支持分页和按名称搜索")
    @GetMapping
    public ResponseEntity<Page<Course>> list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "课程名称") @RequestParam(required = false) String name) {
        
        Page<Course> page = courseService.list(pageNum, pageSize, name);
        return ResponseEntity.ok(page);
    }
    
    @Operation(summary = "添加课程", description = "添加新的课程")
    @PostMapping
    public ResponseEntity<Course> add(@Validated @RequestBody CourseDTO courseDTO) {
        
        Course course = courseService.add(courseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(course);
    }
    
    @Operation(summary = "更新课程", description = "更新指定ID的课程信息")
    @PutMapping("/{id}")
    public ResponseEntity<Course> update(
            @Parameter(description = "课程ID") @PathVariable Long id,
            @Validated @RequestBody CourseDTO courseDTO) {
        
        Course course = courseService.update(id, courseDTO);
        return ResponseEntity.ok(course);
    }
    
    @Operation(summary = "删除课程", description = "删除指定ID的课程")
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> delete(@Parameter(description = "课程ID") @PathVariable Long id) {
        
        boolean result = courseService.delete(id);
        return ResponseEntity.ok(result);
    }
}