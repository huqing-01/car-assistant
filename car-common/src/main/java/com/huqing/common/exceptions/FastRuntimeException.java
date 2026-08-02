package com.huqing.common.exceptions;

/**
 * @Description 高性能的运行时异常基类，通过牺牲堆栈跟踪（Stack Trace）信息来换取极高的抛出性能
 * @Author 江建辉
 * @Date 2025/1/6 11:38
 **/
public class FastRuntimeException extends RuntimeException {

    /**
     *
     */
    private static final long serialVersionUID = 3971320345280707623L;

    public FastRuntimeException() {
        super();
    }

    public FastRuntimeException(String desc) {
        super(desc);
    }

    public FastRuntimeException(String desc, Throwable cause) {
        super(desc, cause);
    }

    public FastRuntimeException(Throwable cause) {
        super(cause);
    }

    /**
     * Since we override this method, no stacktrace is generated - much faster
     *
     * @return always null
     */
    @Override
    public Throwable fillInStackTrace() {
        return null;
    }
}
