package com.example.md2word.util;

public class MermaidOptions {

    /** 可选：mmdc命令完整路径，不填则走 MMDC_CMD 环境变量，再走 PATH 里的 mmdc/mmdc.cmd */
    private String mmdcCommand;

    /** Mermaid主题：default / neutral / dark / forest */
    private String theme = "default";

    /** 缩放倍率 */
    private Double scale = 1.0;

    /** 背景色 */
    private String backgroundColor = "white";

    /** 超时时间（秒） */
    private long timeoutSeconds = 120;

    /** true=失败即中断；false=失败保留源码继续 */
    private boolean failOnError = false;

    /** 是否保留中间 .mmd 文件 */
    private boolean keepMmdSource = false;

    public String getMmdcCommand() {
        return mmdcCommand;
    }

    public MermaidOptions setMmdcCommand(String mmdcCommand) {
        this.mmdcCommand = mmdcCommand;
        return this;
    }

    public String getTheme() {
        return theme;
    }

    public MermaidOptions setTheme(String theme) {
        this.theme = theme;
        return this;
    }

    public Double getScale() {
        return scale;
    }

    public MermaidOptions setScale(Double scale) {
        this.scale = scale;
        return this;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public MermaidOptions setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
        return this;
    }

    public long getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public MermaidOptions setTimeoutSeconds(long timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
        return this;
    }

    public boolean isFailOnError() {
        return failOnError;
    }

    public MermaidOptions setFailOnError(boolean failOnError) {
        this.failOnError = failOnError;
        return this;
    }

    public boolean isKeepMmdSource() {
        return keepMmdSource;
    }

    public MermaidOptions setKeepMmdSource(boolean keepMmdSource) {
        this.keepMmdSource = keepMmdSource;
        return this;
    }
}