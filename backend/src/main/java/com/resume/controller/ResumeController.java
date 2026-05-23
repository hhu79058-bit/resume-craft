package com.resume.controller;

import com.resume.common.R;
import com.resume.entity.Resume;
import com.resume.entity.ResumeVersion;
import com.resume.service.ExportService;
import com.resume.service.ResumeService;
import com.resume.service.VersionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private ExportService exportService;

    @Autowired
    private VersionService versionService;

    /**
     * 保存简历
     */
    @PostMapping("/save")
    public R<Long> save(@Valid @RequestBody Resume resume) {
        Long id = resumeService.saveResume(resume);
        return R.ok(id);
    }

    /**
     * 查询简历详情
     */
    @GetMapping("/{id}")
    public R<Resume> getById(@PathVariable Long id) {
        Resume resume = resumeService.getById(id);
        if (resume == null) {
            return R.fail("简历不存在");
        }
        return R.ok(resume);
    }

    /**
     * 查询简历列表（分页）
     */
    @GetMapping("/list")
    public R<List<Resume>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Resume> list = resumeService.list(page, size);
        return R.ok(list);
    }

    /**
     * 删除简历
     */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        resumeService.deleteById(id);
        return R.ok();
    }

    /**
     * AI 生成简历内容
     */
    @PostMapping("/generate")
    public R<String> generate(@RequestBody Map<String, Long> body) {
        Long id = body.get("id");
        if (id == null) {
            return R.fail("简历ID不能为空");
        }
        try {
            String content = resumeService.generate(id);
            return R.ok(content);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 导出简历为 Word 文档
     */
    @GetMapping("/{id}/export")
    public void exportDocx(@PathVariable Long id, HttpServletResponse response) {
        try {
            Resume resume = resumeService.getById(id);
            if (resume == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "简历不存在");
                return;
            }
            String filename = URLEncoder.encode(
                    (resume.getName() != null ? resume.getName() : "简历") + ".docx",
                    StandardCharsets.UTF_8
            ).replaceAll("\\+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
            exportService.exportDocx(id, response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("导出简历失败", e);
            if (!response.isCommitted()) {
                try {
                    response.reset();
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":500,\"message\":\"导出失败: " + e.getMessage() + "\",\"data\":null}");
                } catch (Exception ex) {
                    // ignore
                }
            }
        }
    }

    /**
     * 保存简历版本
     */
    @PostMapping("/{id}/version")
    public R<ResumeVersion> saveVersion(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String versionName = body.get("versionName");
        if (versionName == null || versionName.isBlank()) {
            Resume resume = resumeService.getById(id);
            String pos = (resume != null && resume.getTargetPosition() != null) ? resume.getTargetPosition() : "简历";
            versionName = pos + " - " + LocalDate.now();
        }
        try {
            ResumeVersion v = versionService.saveVersion(id, versionName);
            return R.ok(v);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 查询简历的所有版本
     */
    @GetMapping("/{id}/versions")
    public R<List<ResumeVersion>> listVersions(@PathVariable Long id) {
        return R.ok(versionService.listVersions(id));
    }

    /**
     * 恢复到指定版本
     */
    @PostMapping("/version/{versionId}/restore")
    public R<Void> restoreVersion(@PathVariable Long versionId) {
        try {
            versionService.restoreVersion(versionId);
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 删除指定版本
     */
    @DeleteMapping("/version/{versionId}")
    public R<Void> deleteVersion(@PathVariable Long versionId) {
        versionService.deleteVersion(versionId);
        return R.ok();
    }
}
