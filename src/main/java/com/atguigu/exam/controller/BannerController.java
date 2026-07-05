package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Banner;
import com.atguigu.exam.service.BannerService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Banner controller - handles HTTP requests related to banner management
 * Includes image upload, CRUD of banners, status toggling, and more
 */
@Slf4j
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/banners")  // Banner API path prefix
@CrossOrigin  // Allow cross-origin access
@Tag(name = "Banner Management", description = "Banner-related operations, including image upload, CRUD of banners, status management, and more")  // Swagger API group
public class BannerController {
    @Autowired
    private BannerService bannerService;

    /**
     * Upload a banner image
     * @param file the image file
     * @return the image access URL
     */
    @PostMapping("/upload-image")  // Handle POST requests
    @Operation(summary = "Upload a banner image", description = "Upload the image file to the MinIO server and return an accessible image URL")  // API description
    public Result<String> uploadBannerImage(
            @Parameter(description = "The image file to upload, supporting jpg, png, gif, and other formats, size limited to 5MB")
            @RequestParam("file") MultipartFile file) throws Exception {
        String imageUrl = bannerService.uploadBannerImage(file);
        log.info("upload successfully url {}",imageUrl);
        return Result.success(imageUrl, "image upload successfully");
    }

    /**
     * Get the enabled banners (used by the front-end home page)
     * @return the banner list
     */
    @GetMapping("/active")  // Handle GET requests
    @Operation(summary = "Get the enabled banners", description = "Get the list of banners whose status is enabled, for display on the front-end home page")  // API description
    public Result<List<Banner>> getActiveBanners() {
        // 1. Build query conditions using LambdaQueryWrapper
        LambdaQueryWrapper<Banner> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Banner::getIsActive,true);
        queryWrapper.orderByAsc(Banner::getSortOrder);
        // 2. Wrap the result into Result
        List<Banner> bannerList = bannerService.list(queryWrapper);
        Result<List<Banner>> result = Result.success(bannerList);
        // Log the result of this query
        log.info("Successfully call the getactive interface. Count: {}, Data: {}", bannerList.size(), bannerList);
        // 3. Return result

        return result;
    }

    /**
     * Get all banners (used by the admin backend)
     * @return the banner list
     */
    @GetMapping("/list")  // Handle GET requests
    @Operation(summary = "Get all banners", description = "Get the list of all banners, including enabled and disabled ones, for the admin backend")  // API description
    public Result<List<Banner>> getAllBanners() {
        // 1. Query all banner data
        LambdaQueryWrapper<Banner> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Banner::getSortOrder);

        // 2. Wrap the result into Result
        List<Banner> bannerList = bannerService.list(queryWrapper);
        Result<List<Banner>> result = Result.success(bannerList);
        // Log the result of this query
        log.info("Successfully retrieved all banners. Count: {}, Data: {}", bannerList.size(), bannerList);
        // 3. Return result

        return result;
    }

    /**
     * Get a banner by ID
     * @param id the banner ID
     * @return the banner details
     */
    @GetMapping("/{id}")  // Handle GET requests
    @Operation(summary = "Get a banner by ID", description = "Get the detailed information of a single banner by banner ID")  // API description
    public Result<Banner> getBannerById(@Parameter(description = "Banner ID") @PathVariable Long id) {
      Banner banner =   bannerService.getById(id);
      log.info("Successfully get banner {} by id",banner);
      return Result.error("The banner does not exist");
    }

    /**
     * Add a banner
     * @param banner the banner object
     * @return the operation result
     */
    @PostMapping("/add")  // Handle POST requests
    @Operation(summary = "Add a banner", description = "Create a new banner; requires an image URL, title, redirect link, and other information")  // API description
    public Result<String> addBanner(@RequestBody Banner banner) {
        bannerService.save(banner);
        log.info("Succefully save that banner id {}",banner.getId());
        return Result.success(null);
    }

    /**
     * Update a banner
     * @param banner the banner object
     * @return the operation result
     */
    @PutMapping("/update")  // Handle PUT requests
    @Operation(summary = "Update a banner", description = "Update a banner's information, including image, title, redirect link, sort order, and more")  // API description
    public Result<String> updateBanner(@RequestBody Banner banner) {
        bannerService.updateById(banner);
        log.info("successfully update banner id {}",banner.getId());
        return Result.success(null);

    }

    /**
     * Delete a banner
     * @param id the banner ID
     * @return the operation result
     */
    @DeleteMapping("/delete/{id}")  // Handle DELETE requests
    @Operation(summary = "Delete a banner", description = "Delete the specified banner by ID")  // API description
    public Result<String> deleteBanner(@Parameter(description = "Banner ID") @PathVariable Long id) {
        bannerService.removeById(id);
        log.info("Successfully delete banners. id: {}", id);
        return Result.success(null);
    }

    /**
     * Enable/disable a banner
     * @param id the banner ID
     * @param isActive whether to enable it
     * @return the operation result
     */
    @PutMapping("/toggle/{id}")  // Handle PUT requests
    @Operation(summary = "Toggle the banner status", description = "Enable or disable the specified banner; once disabled it will not be shown on the front end")  // API description
    public Result<String> toggleBannerStatus(
            @Parameter(description = "Banner ID") @PathVariable Long id,
            @Parameter(description = "Whether to enable it; true to enable, false to disable") @RequestParam Boolean isActive) {
        //build update condtions
        LambdaUpdateWrapper<Banner> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.eq(Banner::getId,id);
        lambdaUpdateWrapper.set(Banner::getIsActive,isActive);
        bannerService.update(lambdaUpdateWrapper);


        return Result.success(null);
    }
}
