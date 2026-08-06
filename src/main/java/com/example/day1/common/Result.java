package com.example.day1.common;
// 统一返回结果类
// <T> 是泛型，表示 data 字段的类型可以是任意的
// 比如 Result<Article> 的 data 是 Article 类型
// Result<List<Article>> 的 data 是 List<Article> 类型
public class Result<T> {
    private Integer code;// 状态码，200 表示成功，其他表示失败
    private String message;// 提示信息
    private T data;// 返回的数据，泛型

    // 私有构造方法，不让外部直接 new，而是通过静态方法创建
    private Result(Integer code, String message, T data) {
        this.code=code;
        this.message=message;
        this.data=data;
    }
    // 成功时的快捷方法（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<> (200,"操作成功",data);
    }
    // 成功时的快捷方法（不带数据，比如删除操作）
    public static <T> Result<T> success(String message){
        return new Result<>(200,message,null);
    }
    // 失败时的快捷方法
    public static <T> Result<T> error(Integer code,String message){
        return new Result<>(code,message,null);
    }
    // Getter 方法（用于序列化成 JSON） Setter 方法
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
