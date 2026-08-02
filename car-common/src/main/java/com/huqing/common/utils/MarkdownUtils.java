package com.huqing.common.utils;

import com.huqing.common.enums.BusinessResponseCodeEnum;
import com.huqing.common.exceptions.BusinessException;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.resolver.font.DefaultFontProvider;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.layout.font.FontProvider;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;
import com.vladsch.flexmark.util.data.MutableDataSet;
import jakarta.servlet.http.HttpServletResponse;
import org.docx4j.convert.in.xhtml.XHTMLImporterImpl;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
import org.docx4j.openpackaging.parts.WordprocessingML.StyleDefinitionsPart;
import org.docx4j.wml.Styles;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.util.Arrays;

/**
 * @Description markdown文件转成word的工具类
 * @Author huqing
 * @Date 2025/8/19 9:12
 **/
public class MarkdownUtils {
    private static final Logger logger = LoggerFactory.getLogger(MarkdownUtils.class);

    public static void toWord(String markdown, HttpServletResponse response) {

        try {

            // 转换Markdown为HTML
            //MutableDataSet options = new MutableDataSet();

            // 1. 配置选项：启用表格扩展
            MutableDataSet options = new MutableDataSet()
                    .set(Parser.EXTENSIONS, Arrays.asList(TablesExtension.create()));

            Parser parser = Parser.builder(options).build();
            HtmlRenderer renderer = HtmlRenderer.builder(options).build();
            Node document = parser.parse(markdown);
            String html = renderer.render(document);

            // 4. 关键：把可能存在的 \\n 还原成 \n
            html = html.replace("\\n", "\n");

            String fullHtml = wordHtmlTemplate(html);


            // 创建Word文档包
            WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.createPackage();
            // 确保样式部分存在
            MainDocumentPart mainPart = wordMLPackage.getMainDocumentPart();
            // 检查是否已有 StyleDefinitionsPart
            if (mainPart.getStyleDefinitionsPart() == null) {
                // 手动创建并添加
                StyleDefinitionsPart stylePart = new StyleDefinitionsPart();
                mainPart.addTargetPart(stylePart);

                // 初始化默认样式内容
                Styles styles = new Styles();
                stylePart.setContents(styles);
            }

            // 设置XHTML导入器
            XHTMLImporterImpl xhtmlImporter = new XHTMLImporterImpl(wordMLPackage);

            Document jsoupDoc = Jsoup.parse(fullHtml);
            jsoupDoc.outputSettings()
                    .syntax(Document.OutputSettings.Syntax.xml)
                    .escapeMode(org.jsoup.nodes.Entities.EscapeMode.xhtml)
                    .prettyPrint(false);

            String cleanXhtml = jsoupDoc.outerHtml();

            // 导入HTML内容
            wordMLPackage.getMainDocumentPart().getContent().addAll(
                    xhtmlImporter.convert(cleanXhtml, null));

            /* 输出字节数组 */
            wordMLPackage.save(response.getOutputStream());

            // 保存文档
            //Docx4J.save(wordMLPackage, response.getOutputStream(), Docx4J.FLAG_NONE);

        } catch (Exception e) {
            logger.error("markdown transform to word error ", e);
            throw new BusinessException(BusinessResponseCodeEnum.FILE_EXPORT_FAIL.getCode(), "消息导出失败");

        }
    }

    public static void toPdf(String markdown, HttpServletResponse response) {

        try {
            // 转换Markdown为HTML
            //MutableDataSet options = new MutableDataSet();

            // 1. 配置选项：启用表格扩展
            MutableDataSet options = new MutableDataSet()
                    .set(Parser.EXTENSIONS, Arrays.asList(TablesExtension.create()));

            Parser parser = Parser.builder(options).build();
            HtmlRenderer renderer = HtmlRenderer.builder(options).build();
            Node document = parser.parse(markdown);
            String html = renderer.render(document);

            String fullHtml = pdfHtmlTemplate(html);

            // 使用JSoup解析HTML并转换为XHTML
            Document xhtmlDoc = Jsoup.parse(html);
            xhtmlDoc.outputSettings(new Document.OutputSettings().syntax(Document.OutputSettings.Syntax.xml));

            // 调整图片大小，不然图片高度显示不全
            xhtmlDoc.select("img").forEach(img -> {
                // 设置图片宽度和高度自适应
                img.attr("style", "max-width: 100%; height: auto;");
            });

            // 定义默认字体
            ConverterProperties converterProperties = new ConverterProperties();
            FontProvider fontProvider = new DefaultFontProvider(true, false, false);

            // 写法1
            // 宋体
            // URL url = new MarkdownToPdf().getClass().getClassLoader().getResource("font/SimSun.ttf");
            // 无衬线
            // URL url = new MarkdownToPdf().getClass().getClassLoader().getResource("font/NotoSansCJKsc-Regular.otf");
            // 有衬线
            // URL url = new MarkdownToPdf().getClass().getClassLoader().getResource("font/NotoSerifCJKsc-Regular.otf");
            // URL url = new MarkdownToPdf().getClass().getClassLoader().getResource("font/NotoSerifCJKsc-Light.otf");
            // fontProvider.addFont(url.getPath(), PdfEncodings.IDENTITY_H);

            // 写法2
            Resource resource = new ClassPathResource("font/SimSun.ttf");
            fontProvider.addFont(resource.getInputStream().readAllBytes(), PdfEncodings.IDENTITY_H);
            converterProperties.setFontProvider(fontProvider);
            // Html 转化为 pdf
            //HtmlConverter.convertToPdf(xhtmlDoc.html(), response.getOutputStream(), converterProperties);
            HtmlConverter.convertToPdf(fullHtml, response.getOutputStream(), converterProperties);
            System.out.println("PDF创建成功！");

        } catch (IOException e) {
            System.err.println("文件读取/写入错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 把markdown转成word之前，需要先把markdown转html，再把html转成word，而在把html转成word之前，需要给html加一些样式
     **/
    private static String wordHtmlTemplate(String html) {
        String fullHtml = """
                <!DOCTYPE html>
                <html lang="zh-CN"
                      xmlns:o="urn:schemas-microsoft-com:office:office"
                      xmlns:w="urn:schemas-microsoft-com:office:word">
                <head>
                    <meta charset="UTF-8"/>
                    <title>Document</title>
                
                    <!--[if gte mso 9]>
                    <xml>
                        <w:WordDocument>
                            <w:View>Web</w:View>
                            <w:Compatibility>
                                <w:BreakWrappedTables/>
                                <w:SnapToGridInCell/>
                                <w:WrapTextWithPunct/>
                                <w:UseAsianBreakRules/>
                            </w:Compatibility>
                        </w:WordDocument>
                    </xml>
                    <![endif]-->
                
                    <style type="text/css">
                        /* 全局 */
                        body{
                            margin: 40px;
                            font-family: "Microsoft YaHei", "PingFang SC", "SimSun", sans-serif;
                            font-size: 14px;
                            line-height: 1.75;
                            color: #222;
                        }
                
                        /* 标题 */
                        h1,h2,h3,h4,h5,h6{
                            margin: 18px 0 8px;
                            font-weight: bold;
                            color:#000;
                            page-break-after: avoid;
                        }
                        h1{ font-size: 24px; border-bottom: 2px solid #000; padding-bottom: 4px; }
                        h2{ font-size: 20px; border-bottom: 1px solid #ccc; padding-bottom: 3px; }
                        h3{ font-size: 18px; }
                        h4{ font-size: 16px; }
                        h5{ font-size: 15px; }
                        h6{ font-size: 14px; color:#555; }
                
                        /* 段落  列表 */
                        p{ margin: 8px 0; }
                        ul,ol{ margin: 8px 0; padding-left: 28px; }
                        li{ margin: 4px 0; }
                
                        /* 强调 / 链接 */
                        strong{ font-weight: bold; }
                        em{ font-style: italic; }
                        a{ color:#0366d6; text-decoration:none; }
                
                        /* 引用块 */
                        blockquote{
                            margin: 12px 0;
                            padding: 0 12px;
                            color: #555;
                            border-left: 4px solid #ccc;
                        }
                
                        /* 表格（Word 友好） */
                        table{
                            border-collapse: collapse;
                            mso-table-layout-alt: fixed;
                            width: 100%;
                            margin: 12px 0;
                        }
                        table, th, td{
                            border: 1px solid #000;
                        }
                        th, td{
                            padding: 6px 10px;
                            vertical-align: top;
                            word-wrap: break-word;
                        }
                        th{
                            background: #f2f2f2;
                            font-weight: bold;
                        }
                
                        /* 图片 */
                        img{
                            max-width: 100%;
                            height: auto;
                            margin: 8px 0;
                            display: inline-block;
                        }
                
                         /* 4. 行内代码 / 代码块 */
                        code{
                            font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, Courier, monospace;
                            font-size: 13px;
                            background: #f6f8fa;
                            padding: 2px 4px;
                            border-radius: 3px;
                            color: #d73a49;
                        }
                        pre{
                            background: #f6f8fa;
                            padding: 14px 16px;
                            border-radius: 6px;
                            overflow-x: auto;
                            line-height: 1.45;
                            margin: 1em 0;
                        }
                        pre code{ background:none; padding:0; color:#333; }
                    </style>
                </head>
                <body>
                """ + html + """
                </body>
                </html>
                """;
        return fullHtml;
    }

    /**
     * 把markdown转成pdf之前，需要先把markdown转html，再把html转成pdf，而在把html转成pdf之前，需要给html加一些样式
     **/
    private static String pdfHtmlTemplate(String html) {
        String fullHtml = """
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                    <meta charset="UTF-8"/>
                    <title>Document</title>
                    <style>
                        /* 0. 全局 */
                        html{ margin:0; padding:0; }
                        body{
                            font-family: "PingFang SC", "Helvetica Neue", Arial, "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
                            font-size: 14px;
                            line-height: 1.75;
                            color: #222;
                            margin: 40px 50px;           /* 四周留白 */
                            background: #fff;
                        }
                
                        /* 1. 标题 */
                        h1,h2,h3,h4,h5,h6{ margin: 1.2em 0 0.6em; font-weight: 600; color:#000; }
                        h1{ font-size: 28px; border-bottom: 2px solid #000; padding-bottom: 4px; }
                        h2{ font-size: 24px; border-bottom: 1px solid #ddd; padding-bottom: 3px; }
                        h3{ font-size: 20px; }
                        h4{ font-size: 18px; }
                        h5{ font-size: 16px; }
                        h6{ font-size: 14px; color:#555; }
                
                        /* 2. 段落 & 列表 */
                        p{ margin: 0.6em 0; }
                        ul,ol{ margin: 0.6em 0; padding-left: 28px; }
                        li{ margin: 0.25em 0; }
                
                        /* 3. 链接 & 强调 */
                        a{ color:#0366d6; text-decoration:none; }
                        a:hover{ text-decoration:underline; }
                        strong{ font-weight: 700; }
                        em{ font-style: italic; }
                
                        /* 4. 行内代码 / 代码块 */
                        code{
                            font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, Courier, monospace;
                            font-size: 13px;
                            background: #f6f8fa;
                            padding: 2px 4px;
                            border-radius: 3px;
                            color: #d73a49;
                        }
                        pre{
                            background: #f6f8fa;
                            padding: 14px 16px;
                            border-radius: 6px;
                            overflow-x: auto;
                            line-height: 1.45;
                            margin: 1em 0;
                        }
                        pre code{ background:none; padding:0; color:#333; }
                
                        /* 5. 引用块 */
                        blockquote{
                            margin: 1em 0;
                            padding: 0 1em;
                            color: #6a737d;
                            border-left: 4px solid #dfe2e5;
                        }
                
                        /* 6. 表格（核心） */
                        table{
                            border-collapse: collapse;
                            width: 100%;
                            margin: 1em 0;
                        }
                        th,td{
                            border: 1px solid #bbb;
                            padding: 8px 12px;
                            text-align: left;
                            vertical-align: top;
                        }
                        th{
                            background: #f2f2f2;
                            font-weight: 600;
                        }
                        /* 斑马线可选 */
                        tbody tr:nth-child(even){
                            background: #fafafa;
                        }
                
                        /* 7. 图片 */
                        img{
                            max-width: 100%;
                            height: auto;
                            margin: 0.5em 0;
                            display: block;
                        }
                
                        /* 8. 打印/PDF 优化 */
                        @media print{
                            body{ margin: 20px; }
                            h1,h2,h3{ page-break-after: avoid; }
                            table{ page-break-inside: avoid; }
                            thead{ display: table-header-group; }   /* 每页重复表头 */
                        }
                    </style>
                </head>
                <body>
                """ + html + """
                </body>
                </html>
                """;
        return fullHtml;
    }
}
