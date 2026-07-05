package com.atguigu.exam.service;

import com.atguigu.exam.entity.Banner;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;

/**
 * Banner service interface
 */
public interface BannerService extends IService<Banner> {
    /**
     *
     * @return image url
     */

    String uploadBannerImage(MultipartFile file) throws Exception;
}