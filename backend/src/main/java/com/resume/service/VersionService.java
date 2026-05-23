package com.resume.service;

import com.resume.entity.ResumeVersion;
import java.util.List;

public interface VersionService {
    ResumeVersion saveVersion(Long resumeId, String versionName);
    List<ResumeVersion> listVersions(Long resumeId);
    void restoreVersion(Long versionId);
    void deleteVersion(Long versionId);
}
