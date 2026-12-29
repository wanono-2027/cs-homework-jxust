package com.jxust.homework.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.net.URI;

/**
 * 启动后打印系统访问地址；开启 app.open-browser 时自动打开默认浏览器，
 * 便于在 IDEA 中一键运行后直接进入系统界面。
 */
@Component
public class BrowserLauncher {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    public BrowserLauncher(@Value("${server.port:8081}") int port,
                           @Value("${app.open-browser:false}") boolean openBrowser) {
        String url = "http://127.0.0.1:" + port;
        log.info("系统访问地址：{}", url);
        if (!openBrowser || GraphicsEnvironment.isHeadless()) {
            return;
        }
        Thread opener = new Thread(() -> {
            try {
                Thread.sleep(3000);
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI.create(url));
                    log.info("已在默认浏览器中打开 {}", url);
                }
            } catch (Exception e) {
                log.warn("自动打开浏览器失败，请手动访问 {}", url, e);
            }
        }, "open-browser");
        opener.setDaemon(true);
        opener.start();
    }
}
