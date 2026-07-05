package com.atguigu.exam.service;

import com.atguigu.exam.entity.Paper;
import com.atguigu.exam.vo.AiPaperVo;
import com.atguigu.exam.vo.PaperVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * Paper service interface
 */
public interface PaperService extends IService<Paper> {

    Paper updatePaper(Integer id, PaperVo paperVo);

    Paper cratePaper(PaperVo paperVo);

    Paper aicreatePaper(AiPaperVo aiPaperVo);

    void removePaper(Integer id);

    Paper getPaperById(Integer id);
} 