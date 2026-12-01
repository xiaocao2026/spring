package com.example.day1.common;

/**
 * 系统通知文案常量。
 *
 * <p>管理员处置结果、平台公告通过站内私信通知当事人，文案集中定义避免多处重复与不一致。</p>
 */
public final class SystemNotice {

    /** 文章被下架：告知已转私密并给出申诉路径 */
    private static final String ARTICLE_TAKEN_DOWN =
            "【系统通知】您的文章《%s》因违规已被管理员下架，现已转为私密（仅您自己可见）。"
                    + "如认为处理有误，可前往文章详情页提交申诉。";

    /** 申诉获批：仅表示复核通过，恢复公开仍需管理员操作 */
    private static final String APPEAL_APPROVED =
            "【系统通知】您对文章《%s》的申诉已通过，管理员将尽快把文章恢复为公开，请耐心等待。";

    /** 申诉被驳回：维持下架 */
    private static final String APPEAL_REJECTED =
            "【系统通知】您对文章《%s》的申诉未通过，维持原处理决定。处理结果：%s";

    /** 管理员恢复公开 */
    private static final String ARTICLE_RESTORED =
            "【系统通知】您对文章《%s》的申诉复核通过，管理员已将该文章恢复为公开。";

    /** 平台公告广播 */
    private static final String ANNOUNCEMENT = "【平台公告】%s\n%s";

    /** 举报处理结果通知举报人 */
    private static final String REPORT_TO_REPORTER =
            "【举报处理结果】您举报的%s已处理，处理结果：%s。%s";

    /** 举报处理结果通知被举报内容作者 */
    private static final String REPORT_TO_AUTHOR =
            "【内容处理结果】您的%s经管理员核实，处理结果：%s。%s";

    private SystemNotice() {
        // 常量类，禁止实例化
    }

    public static String articleTakenDown(String articleTitle) {
        return String.format(ARTICLE_TAKEN_DOWN, articleTitle);
    }

    public static String appealApproved(String articleTitle) {
        return String.format(APPEAL_APPROVED, articleTitle);
    }

    public static String appealRejected(String articleTitle, String handleResult) {
        return String.format(APPEAL_REJECTED, articleTitle, handleResult);
    }

    public static String articleRestored(String articleTitle) {
        return String.format(ARTICLE_RESTORED, articleTitle);
    }

    public static String announcement(String title, String content) {
        return String.format(ANNOUNCEMENT, title, content);
    }

    /** resultText 如"维持原状""已下架"，extra 用于补充说明（可为空） */
    public static String reportToReporter(String targetLabel, String resultText, String extra) {
        return String.format(REPORT_TO_REPORTER, targetLabel, resultText, emptyToDefault(extra));
    }

    public static String reportToAuthor(String targetLabel, String resultText, String extra) {
        return String.format(REPORT_TO_AUTHOR, targetLabel, resultText, emptyToDefault(extra));
    }

    private static String emptyToDefault(String extra) {
        return extra == null || extra.trim().isEmpty() ? "感谢您的理解与支持。" : extra.trim();
    }
}
