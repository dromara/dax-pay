package cn.daxpay.open.platform.capability.file.controller;

import cn.daxpay.open.platform.capability.file.param.FileUploadConfirmParam;
import cn.daxpay.open.platform.capability.file.param.FileUploadPresignParam;
import cn.daxpay.open.platform.capability.file.result.FileUploadPresignResult;
import cn.daxpay.open.platform.capability.file.service.PlatformFileService;
import cn.daxpay.open.platform.core.annotation.IgnoreAuth;
import cn.daxpay.open.platform.core.annotation.PermCode;
import cn.daxpay.open.platform.core.code.PermCodes;
import cn.daxpay.open.platform.core.exception.BizException;
import cn.daxpay.open.platform.core.rest.Res;
import cn.daxpay.open.platform.core.rest.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cn.daxpay.open.platform.capability.auth.util.SecurityUtil;
import jakarta.validation.constraints.Size;

/// # 平台文件控制器
///
/// 提供平台文件的上传、访问、下载等功能。
/// 基于S3预签名URL实现前端直传，减少服务器压力。
@Slf4j
@PermCode(menuCode = PermCodes.System.File.MENU)
@Validated
@Tag(name = "平台文件管理")
@RestController
@RequestMapping("/file/platform")
@RequiredArgsConstructor
public class PlatformFileController {

    private final PlatformFileService platformFileService;

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "获取上传预签名URL")
    @PostMapping("/upload/presign")
    public Result<FileUploadPresignResult> getUploadPresignUrl(@RequestBody FileUploadPresignParam param) {
        return Res.ok(platformFileService.getUploadPresignUrl(param));
    }

    @PermCode(code = PermCodes.Action.MANAGE)
    @Operation(summary = "确认上传")
    @PostMapping("/upload/confirm")
    public Result<Void> confirmUpload(@RequestBody @Valid FileUploadConfirmParam param) {
        platformFileService.confirmUpload(param);
        return Res.ok();
    }

    /// 批量解析当前上传人的附件，匿名路径只提供公开资源
    @IgnoreAuth(login = true)
    @PostMapping("/access-urls")
    public Result<Map<String, String>> accessUrls(@RequestBody @Size(min = 1, max = 50) List<String> filenames,
                                                  @RequestParam(defaultValue = "false") boolean download) {
        Long operator = SecurityUtil.getUserId();
        Map<String, String> urls = new LinkedHashMap<>();
        for (String name : filenames) {
            urls.put(name, download ? platformFileService.getDownloadUrlByFilename(name, operator, false)
                    : platformFileService.getAccessUrlByFilename(name, operator, false));
        }
        return Res.ok(urls);
    }

    /// 根据文件名访问文件（预览）
    /// 直接重定向到文件访问URL
    @IgnoreAuth
    @Operation(summary = "根据文件名访问文件（预览）")
    @GetMapping("/access/{filename}")
    public void accessByFilename(HttpServletResponse response, @PathVariable String filename) {
        try {
            String accessUrl = platformFileService.getAccessUrlByFilename(filename, null, false);
            response.sendRedirect(accessUrl);
        } catch (IOException e) {
            log.error("访问文件失败", e);
            response.setStatus(HttpStatus.NOT_FOUND.value());
            // 通用: 文件操作失败
            throw new BizException("error.common.fileOperationFailed", e.getMessage());
        }
    }

    /// 根据文件名下载文件
    /// 直接重定向到下载URL（带Content-Disposition头）
    @IgnoreAuth
    @Operation(summary = "根据文件名下载文件")
    @GetMapping("/download/{filename}")
    public void downloadByFilename(HttpServletResponse response, @PathVariable String filename) {
        try {
            String downloadUrl = platformFileService.getDownloadUrlByFilename(filename, null, false);
            response.sendRedirect(downloadUrl);
        } catch (IOException e) {
            log.error("下载文件失败", e);
            response.setStatus(HttpStatus.NOT_FOUND.value());
            // 通用: 文件操作失败
            throw new BizException("error.common.fileOperationFailed", e.getMessage());
        }
    }
}

