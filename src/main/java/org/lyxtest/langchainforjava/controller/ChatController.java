package org.lyxtest.langchainforjava.controller;


import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.lyxtest.langchainforjava.assistant.ChatAssistant;
import org.lyxtest.langchainforjava.bean.ChatForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// 输入文本-->获取
@Controller
@AllArgsConstructor
@RequestMapping("/assistant")
public class ChatController {

    @Autowired
    private ChatAssistant chatAssistant;

    @Operation(summary = "对话")
    @PostMapping("/chat")
    @ResponseBody
    public String chat(@RequestBody ChatForm chatForm) {
        // 系统提示词
        return chatAssistant.chat(chatForm.getMemoryId(), chatForm.getMessage());
    }

    @Operation(summary = "返回页面")
    @GetMapping("/page")
    public String page() {
        return "chat";
    }

    @Operation(summary = "获取本地txt文件名")
    @GetMapping("/txt-files")
    @ResponseBody
    public List<String> getTxtFiles() {
        File dir = new File("G:\\medical_knowledge");
        if (!dir.exists() || !dir.isDirectory()) return Collections.emptyList();
        String[] files = dir.list((d, name) -> name.toLowerCase().endsWith(".txt"));
        return files == null ? Collections.emptyList() : Arrays.asList(files);
    }

    @Operation(summary = "上传txt文件")
    @PostMapping("/upload")
    @ResponseBody
    public String uploadTxtFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".txt")) {
            return "只允许上传txt文件";
        }
        try {
            File dest = new File("G:\\medical_knowledge", file.getOriginalFilename());
            file.transferTo(dest);
            return "success";
        } catch (Exception e) {
            return "上传失败: " + e.getMessage();
        }
    }

} 