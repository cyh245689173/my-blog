package com.example.pixelblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.pixelblog.common.result.PageResult;
import com.example.pixelblog.dto.request.MomentSaveRequest;
import com.example.pixelblog.dto.request.PageQueryDTO;
import com.example.pixelblog.dto.response.MomentVO;
import com.example.pixelblog.entity.Moment;

/**
 * 朋友圈动态服务
 */
public interface MomentService extends IService<Moment> {

    /**
     * 时间轴分页（发布时间倒序，同刻按 id 倒序保证稳定翻页）
     */
    PageResult<MomentVO> pageMoments(PageQueryDTO query);

    MomentVO createMoment(MomentSaveRequest request);

    MomentVO updateMoment(Long id, MomentSaveRequest request);

    void deleteMoment(Long id);
}
