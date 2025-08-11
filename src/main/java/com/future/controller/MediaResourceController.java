package com.future.controller;

import com.future.domain.vo.MediaResourceVO;
import com.future.service.MediaResourceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Api("媒体资源")
@RestController
@RequestMapping("/media")
public class MediaResourceController {

    @Autowired
    private MediaResourceService mediaResourceService;

    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public ResponseEntity<MediaResourceVO> uploadMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("type") int type) {
        MediaResourceVO media = mediaResourceService.uploadMedia(file, title,  type);
        return ResponseEntity.ok(media);
    }

    @ApiOperation("删除文件")
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteMedia(@PathVariable Long id) {
        return ResponseEntity.ok(mediaResourceService.deleteMedia(id));
    }

    @ApiOperation("获取文件信息")
    @GetMapping("/{id}")
    public ResponseEntity<MediaResourceVO> getMediaInfo(@PathVariable Long id) {
        MediaResourceVO media = mediaResourceService.getMediaInfo(id);
        return media != null ? 
            ResponseEntity.ok(media) : 
            ResponseEntity.notFound().build();
    }

    @ApiOperation("根据文件类型获取文件列表")
    @GetMapping("/type/{fileType}")
    public ResponseEntity<List<MediaResourceVO>> getByType(@PathVariable String fileType) {
        return ResponseEntity.ok(mediaResourceService.listByType(fileType));
    }

    @ApiOperation("根据用户ID获取文件列表")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MediaResourceVO>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(mediaResourceService.listByUser(userId));
    }

    @ApiOperation("下载文件")
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadMedia(@PathVariable Long id) {
        byte[] fileContent = mediaResourceService.downloadMedia(id);
        if (fileContent == null) {
            return ResponseEntity.notFound().build();
        }
        
        MediaResourceVO media = mediaResourceService.getMediaInfo(id);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + media.getFileName() + "\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(fileContent);
    }

//    @ApiOperation("审核文件")
//    @PutMapping("/approve/{id}")
//    public ResponseEntity<Boolean> approveMedia(@PathVariable Long id) {
//        return ResponseEntity.ok(mediaResourceService.approveMedia(id));
//    }
}