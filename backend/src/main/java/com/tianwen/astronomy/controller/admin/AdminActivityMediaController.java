package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ActivityAlbum;
import com.tianwen.astronomy.entity.ActivityPhoto;
import com.tianwen.astronomy.mapper.ActivityAlbumMapper;
import com.tianwen.astronomy.mapper.ActivityPhotoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/activity-media")
@RequiredArgsConstructor
public class AdminActivityMediaController {

    private final ActivityAlbumMapper activityAlbumMapper;
    private final ActivityPhotoMapper activityPhotoMapper;

    @GetMapping("/albums")
    public ApiResponse<List<ActivityAlbum>> albums(@RequestParam Long activityId) {
        return ApiResponse.ok(activityAlbumMapper.selectList(new LambdaQueryWrapper<ActivityAlbum>()
                .eq(ActivityAlbum::getActivityId, activityId)
                .orderByAsc(ActivityAlbum::getSortOrder)
                .orderByDesc(ActivityAlbum::getCreatedAt)));
    }

    @PostMapping("/albums")
    public ApiResponse<ActivityAlbum> createAlbum(@RequestBody ActivityAlbum album) {
        album.setId(null);
        album.setSortOrder(album.getSortOrder() == null ? 0 : album.getSortOrder());
        activityAlbumMapper.insert(album);
        return ApiResponse.ok(album);
    }

    @PutMapping("/albums/{id}")
    public ApiResponse<ActivityAlbum> updateAlbum(@PathVariable Long id, @RequestBody ActivityAlbum album) {
        if (activityAlbumMapper.selectById(id) == null) {
            throw new BusinessException("Activity album not found");
        }
        album.setId(id);
        activityAlbumMapper.updateById(album);
        return ApiResponse.ok(activityAlbumMapper.selectById(id));
    }

    @DeleteMapping("/albums/{id}")
    public ApiResponse<Void> deleteAlbum(@PathVariable Long id) {
        activityAlbumMapper.deleteById(id);
        return ApiResponse.ok();
    }

    @GetMapping("/photos")
    public ApiResponse<List<ActivityPhoto>> photos(
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long albumId
    ) {
        return ApiResponse.ok(activityPhotoMapper.selectList(new LambdaQueryWrapper<ActivityPhoto>()
                .eq(activityId != null, ActivityPhoto::getActivityId, activityId)
                .eq(albumId != null, ActivityPhoto::getAlbumId, albumId)
                .orderByAsc(ActivityPhoto::getSortOrder)
                .orderByAsc(ActivityPhoto::getId)));
    }

    @PostMapping("/photos")
    public ApiResponse<ActivityPhoto> createPhoto(@RequestBody ActivityPhoto photo) {
        photo.setId(null);
        photo.setSortOrder(photo.getSortOrder() == null ? 0 : photo.getSortOrder());
        activityPhotoMapper.insert(photo);
        return ApiResponse.ok(photo);
    }

    @PutMapping("/photos/{id}")
    public ApiResponse<ActivityPhoto> updatePhoto(@PathVariable Long id, @RequestBody ActivityPhoto photo) {
        if (activityPhotoMapper.selectById(id) == null) {
            throw new BusinessException("Activity photo not found");
        }
        photo.setId(id);
        activityPhotoMapper.updateById(photo);
        return ApiResponse.ok(activityPhotoMapper.selectById(id));
    }

    @DeleteMapping("/photos/{id}")
    public ApiResponse<Void> deletePhoto(@PathVariable Long id) {
        activityPhotoMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

