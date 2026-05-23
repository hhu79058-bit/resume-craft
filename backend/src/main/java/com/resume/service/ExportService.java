package com.resume.service;

import java.io.OutputStream;

public interface ExportService {
    void exportDocx(Long resumeId, OutputStream out);
}
