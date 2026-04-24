package com.xxx.community.module.lost.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xxx.community.module.lost.dto.LostItemPublishDTO;
import com.xxx.community.module.lost.dto.LostItemUpdateStatusDTO;
import com.xxx.community.module.lost.vo.LostItemVO;

import java.util.List;

public interface LostItemService {

    IPage<LostItemVO> getLostItemPage(Integer type, Integer status, Long current, Long size);

    LostItemVO getLostItemDetail(Long id);

    void publishLostItem(LostItemPublishDTO dto);

    void updateStatus(Long id, LostItemUpdateStatusDTO dto);

    List<LostItemVO> getLatestLostItems(Integer limit);

    List<LostItemVO> getUserLostItems(Long userId);

    void claimLostItem(Long id);

    void cancelClaim(Long id);
}
