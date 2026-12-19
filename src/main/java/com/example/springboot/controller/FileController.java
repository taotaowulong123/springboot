package com.example.springboot.controller;

import cn.hutool.core.io.FileUtil;
import com.example.springboot.common.AuthAccess;
import com.example.springboot.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${ip:localhost}")
    String ip;

    @Value("${server.port}")
    String port;

    // 修改存储路径为与当前file文件夹同级的springboot文件夹中的file文件夹
    private static final String ROOT_PATH = System.getProperty("user.dir") + File.separator + "springboot" + File.separator + "files";

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String mainName = FileUtil.mainName(originalFilename);
        String extName = FileUtil.extName(originalFilename);     // 获取上传文件的原始文件名、去除扩展名的文件名和文件扩展名

        if (!FileUtil.exist(ROOT_PATH)) {
            FileUtil.mkdir(ROOT_PATH);          // 确保文件存储目录存在，如果不存在则创建
        }

        String newFilename = System.currentTimeMillis() + "_" + mainName + "." + extName;
        File saveFile = new File(ROOT_PATH + File.separator + newFilename);
        file.transferTo(saveFile);      // 构建新的文件名，以当前时间戳为前缀，将上传的文件保存到服务器指定的路径

        String url = "http://" + ip + ":" + port + "/file/download/" + newFilename;
        return Result.success(url);   //构建文件下载的链接，将链接返回给客户端
    }

    @AuthAccess
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) throws IOException {
        String filePath = ROOT_PATH + File.separator + fileName;

        if (!FileUtil.exist(filePath)) {
            return;
        }

        response.setContentType("image/jpeg");
        response.setHeader("Content-Disposition", "inline; filename=" + fileName);

        byte[] bytes = FileUtil.readBytes(filePath);
        ServletOutputStream outputStream = response.getOutputStream();
        outputStream.write(bytes);
        outputStream.flush();
        outputStream.close();
    }
}
