package com.huqing.common.constants;

/**
 * 缓存加锁的key
 *
 * @author huqing
 * @date 2025/1/9
 */
public interface CacheLockConstants {

    //用户对话相关操作锁
    interface ChatSessionPrefix {

        /**
         * 删除对话记录的操作锁
         */
        String DELETE_CHAT_SESSION = "Lock_User_Delete_Chat_Session_";

        /**
         * 创建会话的操作锁
         */
        String CREATE_CHAT_SESSION = "Lock_User_Create_Chat_Session_";
    }

    //知识库相关操作锁
    interface KnowledgeBasePrefix {

        /**
         * 删除知识库的操作锁
         */
        String DELETE = "Lock_Delete_KnowledgeBase_";

        /**
         * 新增或修改知识库的操作锁
         */
        String SAVE_OR_UPDATE = "Lock_Save_Or_Update_KnowledgeBase_";

        /**
         * 移动知识库
         */
        String MOVE = "Lock_MOVE__KnowledgeBase_";
    }

    //知识库文件相关操作锁
    interface KnowledgeBaseFilePrefix {

        /**
         * 删除文件的操作锁
         */
        String DELETE = "Lock_Delete_KnowledgeBase_File_";

        /**
         * 重命名的操作锁
         */
        String RENAME = "Lock_Rename_KnowledgeBase_File_";

        /**
         * 文件上传的操作锁
         */
        String UPLOAD = "Lock_Upload_KnowledgeBase_File_";

        /**
         * 上传临时文件的操作锁
         */
        String UPLOAD_TEMP = "Lock_KnowledgeBase_Upload_Temp_File_";

        /**
         * 提交文件
         */
        String SUBMIT = "Lock_Submit_KnowledgeBase_File_";

        /**
         * 保存审核历史
         */
        String SAVE_APPROVE_HISTORY = "Lock_Save_Know_Base_File_Approve_History_";
    }

    //部门相关操作锁
    interface DeptPrefix {

        /**
         * 新增公共部门（也就是"未分组"）的操作锁
         */
        String ADD_COMMON_DEPT = "Lock_Add_Common_Dept_";

        /**
         * 删除部门的操作锁
         */
        String DELETE_DEPT = "Lock_Delete_Dept_";

        /**
         * 导入用户
         */
        String IMPORT_USER = "Lock_Import_User_";
    }

    //用户相关操作锁
    interface UserPrefix {

        /**
         * 添加用户
         */
        String ADD_USER = "Lock_Add_User_";

        /**
         * 新增用户，用于往表里插数据
         */
        String INSERT_USER = "Lock_Insert_User_";
    }

    //用户反馈相关
    interface UserFeedbackPrefix {
        /**
         * 添加用户反馈
         */
        String ADD_USER_FEEDBACK = "Lock_Add_User_Feedback_";

        /**
         * 删除用户反馈
         */
        String DELETE_USER_FEEDBACK = "Lock_Delete_User_Feedback_";

        /**
         * 处理用户反馈
         */
        String DEAL_USER_FEEDBACK = "Lock_Deal_User_Feedback_";
    }

    //通知相关
    interface NotificationPrefix {
        /**
         * 用户阅读通知
         */
        String USER_READ_NOTIFICATION = "Lock_User_Read_Notification_";
    }

    // 报告会话相关
    interface ReportSessionPrefix {

        // 删除会话
        String DELETE_REPORT_SESSION = "Lock_Delete_Report_Session_";

        // 新增会话
        String ADD_REPORT_SESSION = "Lock_Add_Report_Session_";
    }

    //用户AI报告相关
    interface UserReportPrefix {

        /**
         * 新增报告大纲
         */
        String ADD_REPORT_OUTLINE = "Lock_Add_Report_Outline_";

        /**
         * 修改AI报告
         */
        String UPDATE_USER_REPORT = "Lock_Update_User_Report_";

        /**
         * 修改报告标题
         */
        String UPDATE_USER_REPORT_TITLE = "Lock_Update_User_Report_Title_";

        /**
         * 保存优化后的报告
         */
        String SAVE_OPTIMIZED_REPORT = "Lock_Save_Optimized_Report_";

        /**
         * 分享报告
         */
        String SHARE_USER_REPORT = "Lock_Share_User_Report_";

        /**
         * 提交AI报告
         */
        String SUBMIT_USER_REPORT = "Lock_Submit_User_Report_";

        /**
         * 提交AI报告
         */
        String APPROVE_USER_REPORT = "Lock_Approve_User_Report_";

        /**
         * 删除公共报告
         */
        String DELETE_PUBLIC_USER_REPORT = "Lock_Delete_Public_User_Report_";

        /**
         * 新增公共报告
         */
        String ADD_PUBLIC_USER_REPORT = "Lock_Add_Public_User_Report_";


        /**
         * 删除AI报告
         */
        String DELETE_USER_REPORT = "Lock_Delete_User_Report_";

        /**
         * 定稿
         */
        String FINISH_USER_AI_REPORT = "Lock_Finish_User_Ai_Report_";
    }

    //模板相关
    interface TemplatePrefix {
        /**
         * 删除模板
         */
        String DELETE_TEMPLATE = "Lock_Delete_Template_";

        /**
         * 提交模板
         */
        String SUBMIT_TEMPLATE = "Lock_Submit_Template_";

        /**
         * 审核模板
         */
        String APPROVE_TEMPLATE = "Lock_Approve_Template_";

        /**
         * 保存审核历史
         */
        String SAVE_APPROVE_HISTORY = "Lock_Save_Template_Approve_History_";

        /**
         * 新增公共模板
         */
        String ADD_PUBLIC_TEMPLATE = "Lock_Add_Public_Template_";
    }

    //审核历史
    interface ApproveHistoryPrefix {
        /**
         * 新增审核记录
         */
        String ADD_APPROVE_HISTORY = "Lock_Add_Approve_History_";
    }


    //定时任务
    interface JobPrefix {
        /**
         * 新增AI对话时上传的临时文件
         */
        String DELETE_CHAT_TEMP_FILE = "Lock_Delete_Chat_Temp_file_";
    }
}
