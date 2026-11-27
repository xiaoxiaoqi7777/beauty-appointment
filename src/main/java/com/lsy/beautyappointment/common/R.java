package com.lsy.beautyappointment.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结构。
 *
 * <p>所有接口统一返回 {@code code / message / data} 三段结构，
 * 前端只需判断 {@code code == 200} 即可。</p>
 *
 * @param <T> 业务数据类型
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 成功状态码 */
    public static final int CODE_SUCCESS = 200;
    /** 参数或业务校验失败 */
    public static final int CODE_BAD_REQUEST = 400;
    /** 未登录 */
    public static final int CODE_UNAUTHORIZED = 401;
    /** 无权限 */
    public static final int CODE_FORBIDDEN = 403;
    /** 系统异常 */
    public static final int CODE_ERROR = 500;

    /** 业务状态码 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 业务数据 */
    private T data;

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.setCode(CODE_SUCCESS);
        r.setMessage("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> R<T> fail(String message) {
        return fail(CODE_BAD_REQUEST, message);
    }

    public static <T> R<T> fail(int code, String message) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setMessage(message);
        return r;
    }
}
