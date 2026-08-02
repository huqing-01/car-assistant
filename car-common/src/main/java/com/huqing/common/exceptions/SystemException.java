package com.huqing.common.exceptions;

import java.util.concurrent.atomic.AtomicLong;

public abstract class SystemException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 7582442069463082499L;
    static AtomicLong atomicLong = new AtomicLong(System.currentTimeMillis());
    String id;

    protected int code;

    protected String msg;

    public SystemException() {
        super();
        setId();
    }

    public SystemException(String message) {
        super(message);
        setId();
    }

    public SystemException(String message, Throwable cause) {
        super(message, cause);
        setId();
    }

    void setId() {
        long nid = atomicLong.incrementAndGet();
        id = Long.toString(nid, 26);
    }

    public abstract String getErrorTitle();

    public abstract String getErrorDescription();

    public boolean isSourceAvailable() {
        return this instanceof SourceAttachment;
    }

    public Integer getLineNumber() {
        return -1;
    }

    public String getSourceFile() {
        return "";
    }

    public String getId() {
        return id;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
