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

package com.huqing.common.constants;

/**
 * @author lengleng
 * @date 2019/2/1
 */
public interface CommonConstants {

    /**
     * 删除
     */
    String STATUS_DEL = "1";

    /**
     * 正常
     */
    String STATUS_NORMAL = "0";

    /**
     * 锁定
     */
    String STATUS_LOCK = "9";

    /**
     * 菜单树根节点
     */
    Long MENU_TREE_ROOT_ID = -1L;

    /**
     * 菜单
     */
    String MENU = "0";

    /**
     * 编码
     */
    String UTF8 = "UTF-8";

    /**
     * JSON 资源
     */
    String CONTENT_TYPE = "application/json; charset=utf-8";

    /**
     * 前端工程名
     */
    String FRONT_END_PROJECT = "pig-ui";

    /**
     * 后端工程名
     */
    String BACK_END_PROJECT = "pig";

    /**
     * 失败标记
     */
    Integer FAIL = 5000000;

    /**
     * 令牌过期
     */
    Integer TOKEN_OVERDUE = 4240000;

    /**
     * 认证失败
     */
    Integer AUTH_FAILED = 4010000;

    /**
     * 权限不足
     */
    Integer AUTH_FORBIDDEN = 4030000;

    /**
     * 当前页
     */
    String CURRENT = "current";

    /**
     * size
     */
    String SIZE = "size";

    /**
     * 请求开始时间
     */
    String REQUEST_START_TIME = "REQUEST-START-TIME";

    /**
     * chatgpt默认注册用户角色
     */
    String CHATGPT_USER_DEFAULT_ROLE = "CHATGPT_USER_DEFAULT_ROLE";

}
