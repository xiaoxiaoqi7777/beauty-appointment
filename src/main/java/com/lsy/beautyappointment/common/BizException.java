package com.lsy.beautyappointment.common;

/**
 * 业务异常。
 *
 * <p>用于表达可预期的业务校验失败（如次数不足、状态不允许等），
 * 由 {@link GlobalExceptionHandler} 转换为统一响应，不打印堆栈。</p>
 */
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BizException(String message) {
        this(R.CODE_BAD_REQUEST, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
