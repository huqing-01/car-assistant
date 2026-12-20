package com.huqing.icu;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 头像上传（D-05 后端）集成测试：multipart 上传、魔数/类型/大小校验、静态资源访问、update_profile 联动。
 * 使用真实 Spring Boot + 真实 MySQL/Redis，文件写入本地上传目录，用例结束后清理测试产生的文件。
 */
class FileUploadIntegrationTest extends AbstractApiIntegrationTest {

    /**
     * 合法 PNG 文件头（8 字节签名 + IHDR 起始）
     */
    private static final byte[] PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    /**
     * 合法 JPEG 文件头：FF D8 FF E0 + JFIF
     */
    private static final byte[] JPG_BYTES = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0,
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01
    };

    /**
     * 合法 WEBP 文件头：RIFF + 4 字节长度 + WEBP
     */
    private static final byte[] WEBP_BYTES = new byte[]{
            'R', 'I', 'F', 'F', 0x00, 0x00, 0x00, 0x00, 'W', 'E', 'B', 'P'
    };

    @Value("${app.upload.avatar-dir:./uploads/avatar}")
    private String avatarDir;

    /**
     * 本次用例上传成功的文件（文件名），用于清理
     */
    private final Set<String> uploadedFiles = ConcurrentHashMap.newKeySet();

    private Path avatarDirPath() {
        return Paths.get(avatarDir).toAbsolutePath().normalize();
    }

    private long countFilesInAvatarDir() {
        Path dir = avatarDirPath();
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.count();
        } catch (Exception e) {
            return -1;
        }
    }

    @AfterEach
    void cleanUploadedTestFiles() throws Exception {
        Path dir = avatarDirPath();
        for (String name : uploadedFiles) {
            Files.deleteIfExists(dir.resolve(name));
        }
        uploadedFiles.clear();
    }

    private MockMultipartFile mockFile(String originalName, String contentType, byte[] bytes) {
        return new MockMultipartFile("file", originalName, contentType, bytes);
    }

    private MvcResult upload(String token, MockMultipartFile file) throws Exception {
        MockMultipartHttpServletRequestBuilder builder = MockMvcRequestBuilders.multipart("/api/file/upload/avatar");
        if (file != null) {
            builder.file(file);
        }
        if (token != null) {
            builder.header("token", token);
        }
        return mockMvc.perform(builder).andReturn();
    }

    /**
     * 断言上传成功：返回 data.url=prefix/<32位uuid>.<ext>，记录文件名以便清理，并校验文件真实落盘
     */
    private String assertUploadOk(MvcResult result, String expectedExt, byte[] expectedBytes) throws Exception {
        JsonNode data = assertOk(result);
        String url = data.path("url").asText();
        if (url.startsWith("/uploads/avatar/")) {
            // 先登记文件名，保证即使后续断言失败也能在 @AfterEach 清理
            uploadedFiles.add(url.substring(url.lastIndexOf('/') + 1));
        }
        assertTrue(url.matches("^/uploads/avatar/[0-9a-f]{32}\\." + expectedExt + "$"),
                "返回 url 应为 /uploads/avatar/<32位uuid>." + expectedExt + "，实际=" + url);
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        uploadedFiles.add(fileName);
        Path saved = avatarDirPath().resolve(fileName);
        assertTrue(Files.exists(saved), "上传文件应真实落盘: " + saved);
        assertArrayEquals(expectedBytes, Files.readAllBytes(saved), "落盘内容应与上传字节一致");
        return url;
    }

    @Test
    @DisplayName("上传头像 PNG：返回相对 URL、文件落盘、GET 静态访问 200 且字节一致、update_profile 可用该 URL")
    void uploadAvatar_png_success_staticAccess_andProfileLink() throws Exception {
        LoginInfo user = loginAs("test_qa_upload_u1", null);

        String url = assertUploadOk(upload(user.token(), mockFile("test_qa_avatar.png", "image/png", PNG_BYTES)),
                "png", PNG_BYTES);

        // 静态资源访问无需 token
        MvcResult staticResult = mockMvc.perform(MockMvcRequestBuilders.get(url)).andReturn();
        assertEquals(200, staticResult.getResponse().getStatus(), "GET " + url + " 应返回 200");
        assertArrayEquals(PNG_BYTES, staticResult.getResponse().getContentAsByteArray(), "静态访问返回的图片字节应与上传一致");

        // update_profile 仅传头像 URL 可保存（D-05：后端允许仅改头像），/api/user/info 返回该 URL
        assertEquals(1, assertOk(postJson("/api/user/update_profile", user.token(), map("avatarUrl", url))).asInt());
        JsonNode info = assertOk(getJson("/api/user/info", user.token()));
        assertEquals(url, info.path("avatarUrl").asText(), "用户头像应保存为服务端相对 URL");
        assertEquals("微信用户", info.path("nickname").asText(), "未传昵称应保留原昵称");
    }

    @Test
    @DisplayName("上传头像：jpg / webp 魔数同样识别成功并给出对应扩展名 URL")
    void uploadAvatar_jpgAndWebp_supported() throws Exception {
        LoginInfo user = loginAs("test_qa_upload_u2", null);

        String jpgUrl = assertUploadOk(upload(user.token(), mockFile("photo.JPG", "image/jpeg", JPG_BYTES)),
                "jpg", JPG_BYTES);
        assertTrue(jpgUrl.endsWith(".jpg"));

        String webpUrl = assertUploadOk(upload(user.token(), mockFile("photo.webp", "image/webp", WEBP_BYTES)),
                "webp", WEBP_BYTES);
        assertTrue(webpUrl.endsWith(".webp"));
    }

    @Test
    @DisplayName("上传头像鉴权：无 token / 无效 token 返回 5020002，且不产生文件")
    void uploadAvatar_requiresLogin() throws Exception {
        long before = countFilesInAvatarDir();
        assertBizError(upload(null, mockFile("a.png", "image/png", PNG_BYTES)), 5020002, "请先登录");
        assertBizError(upload("deadbeef".repeat(4), mockFile("a.png", "image/png", PNG_BYTES)), 5020002, "登录已失效");
        assertEquals(before, countFilesInAvatarDir(), "未登录上传不应写入文件");
    }

    @Test
    @DisplayName("上传头像校验：非法扩展名/伪造图片/错误 Content-Type/空文件均被拒，且不产生文件")
    void uploadAvatar_invalidFilesRejected() throws Exception {
        LoginInfo user = loginAs("test_qa_upload_u3", null);
        long before = countFilesInAvatarDir();

        // 仅支持 jpg/jpeg/png/webp 扩展名
        assertBizError(upload(user.token(), mockFile("test_qa.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8))),
                591001, "仅支持 jpg、jpeg、png、webp 格式的图片");
        // 无扩展名
        assertBizError(upload(user.token(), mockFile("noext", "image/png", PNG_BYTES)),
                591001, "仅支持 jpg、jpeg、png、webp 格式的图片");
        // 扩展名伪装：.png 但内容不是图片（魔数校验失败）
        assertBizError(upload(user.token(), mockFile("fake.png", "image/png", "not an image".getBytes(StandardCharsets.UTF_8))),
                591001, "图片内容无法识别");
        // Content-Type 非图片白名单
        assertBizError(upload(user.token(), mockFile("badct.png", "text/plain", PNG_BYTES)),
                591001, "仅支持 jpg、jpeg、png、webp 格式的图片");
        // 空文件
        assertBizError(upload(user.token(), mockFile("empty.png", "image/png", new byte[0])),
                5170002, "请选择要上传的头像图片");
        // 未携带 file 字段
        assertBizError(upload(user.token(), null), 5170002, "请选择要上传的头像图片");

        assertEquals(before, countFilesInAvatarDir(), "校验失败的上传不应写入任何文件");
    }

    @Test
    @DisplayName("上传头像大小：超过 2MB 被拒 591001；恰好 2MB 边界可保存")
    void uploadAvatar_sizeLimit() throws Exception {
        LoginInfo user = loginAs("test_qa_upload_u4", null);
        long before = countFilesInAvatarDir();

        byte[] oversize = new byte[2 * 1024 * 1024 + 1];
        System.arraycopy(PNG_BYTES, 0, oversize, 0, PNG_BYTES.length);
        assertBizError(upload(user.token(), mockFile("big.png", "image/png", oversize)),
                591001, "头像图片大小不能超过2MB");
        assertEquals(before, countFilesInAvatarDir(), "超限文件不应写入");

        // 边界：恰好 2MB 允许
        byte[] boundary = new byte[2 * 1024 * 1024];
        System.arraycopy(PNG_BYTES, 0, boundary, 0, PNG_BYTES.length);
        String url = assertUploadOk(upload(user.token(), mockFile("boundary.png", "image/png", boundary)),
                "png", boundary);
        assertFalse(url.isEmpty());
    }
}
