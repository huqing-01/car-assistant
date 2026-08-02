/*
 * Copyright (c) 2020 pig4cloud Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.huqing.common.utils;

import com.huqing.common.base.BasicVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 响应信息主体
 *
 * @param <T>
 * @author lengleng
 */
@Data
public class R<T> extends BasicVo implements Serializable {

    // 接口成功，返回状态码 200
    private static final Integer OK = 200;
    // 接口失败，返回状态 500
    private static final Integer FAIL = 500;


    @Schema(name = "code", description = "状态码")
    private Integer code;

    @Schema(name = "msg", description = "提示信息，错误信息")
    private String msg;

    @Schema(name = "data", description = "数据")
    private T data;

    public static <T> R<T> ok() {
        return success("success", null);
    }

    public static <T> R<T> ok(T data) {
        return success("success", data);
    }

    public static <T> R<T> ok(String msg, T data) {
        return success(msg, data);
    }

    public static <T> R<T> fail() {
        return fail("fail", null);
    }

    public static <T> R<T> fail(String msg) {
        return fail(msg, null);
    }

    public static <T> R<T> success(String msg, T data) {
        R<T> result = new R<>();
        result.setCode(OK);
        result.setMsg(msg);
        result.setData(data);
        result.setRequestId(MDCTraceUtil.getRequestId());
        return result;
    }

    public static <T> R<T> fail(String msg, T data) {
        R<T> result = new R<>();
        result.setCode(FAIL);
        result.setMsg(msg);
        result.setData(data);
        result.setRequestId(MDCTraceUtil.getRequestId());
        return result;
    }


}
