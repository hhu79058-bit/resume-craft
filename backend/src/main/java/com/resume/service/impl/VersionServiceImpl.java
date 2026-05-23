package com.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.resume.entity.Resume;
import com.resume.entity.ResumeVersion;
import com.resume.mapper.ResumeMapper;
import com.resume.mapper.ResumeVersionMapper;
import com.resume.service.VersionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class VersionServiceImpl implements VersionService {

    @Autowired
    private ResumeVersionMapper versionMapper;

    @Autowired
    private ResumeMapper resumeMapper;

    @Override
    public ResumeVersion saveVersion(Long resumeId, String versionName) {
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }
        if (resume.getContent() == null || resume.getContent().isBlank()) {
            throw new RuntimeException("简历内容为空，请先生成");
        }

        ResumeVersion version = new ResumeVersion();
        version.setResumeId(resumeId);
        version.setVersionName(versionName);
        version.setTargetPosition(resume.getTargetPosition());
        version.setContent(resume.getContent());
        versionMapper.insert(version);
        return version;
    }

    @Override
    public List<ResumeVersion> listVersions(Long resumeId) {
        return versionMapper.selectList(
            new LambdaQueryWrapper<ResumeVersion>()
                .eq(ResumeVersion::getResumeId, resumeId)
                .orderByDesc(ResumeVersion::getCreatedAt)
        );
    }

    @Override
    @Transactional
    public void restoreVersion(Long versionId) {
        ResumeVersion version = versionMapper.selectById(versionId);
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }
        Resume resume = resumeMapper.selectById(version.getResumeId());
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }
        resume.setContent(version.getContent());
        resumeMapper.updateById(resume);
    }

    @Override
    public void deleteVersion(Long versionId) {
        versionMapper.deleteById(versionId);
    }
}
