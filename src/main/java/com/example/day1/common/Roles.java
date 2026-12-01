package com.example.day1.common;

/**
 * 角色常量：三级权限模型
 *
 * 设计说明：
 * - GUEST(0) 游客：未登录访问者，只能访问公开接口（公开文章、评论列表、用户主页等）。
 *   游客不需要入库，只在权限判断时使用，数据库中不会出现 role=0。
 * - USER(1) 普通用户：登录后的默认角色，可发布/查看/修改自己发布的文章，以及评论、点赞、关注、私信。
 * - ADMIN(3) 管理员：在普通用户能力之上，额外拥有用户管理、内容审核、运维接口访问权限。
 *
 * 注意：原实体注释中的「2=作者」是空设计——所有注册用户都可创作，无需单独作者角色，已废弃。
 * 角色不写入 JWT，鉴权时实时查库，保证角色变更立即生效。
 */
public final class Roles {
    /** 游客：未登录，仅公开资源 */
    public static final int GUEST = 0;
    /** 普通用户：登录后的默认角色 */
    public static final int USER = 1;
    /** 管理员：拥有管理与运维权限 */
    public static final int ADMIN = 3;

    private Roles() {
        // 常量类，禁止实例化
    }
}
