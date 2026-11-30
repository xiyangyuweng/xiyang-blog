//给所有后端接口套一层统一格式

package com.xiyang.my_blog.util;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class Result<T> {

    // 业务结果码，例如 200、400、401、500。
    private int resultCode;

    // 返回给前端的提示信息。
    private String message;

    // 具体业务数据，例如 PageResult。
    private T data;

    // 无参构造方法，方便 JSON 框架创建对象。
    public Result() {
    }

    // 快速设置业务码和提示信息。
    public Result(int resultCode, String message) {
        this.resultCode = resultCode;
        this.message = message;
    }

    // 设置业务数据并返回当前对象，方便链式调用。
    public Result<T> setResultData(T data) {
        this.data = data;
        return this;
    }

    // 输出响应内容，方便日志调试。

   /*这段不用再手写了@Tostring里包括了
   @Override
    public String toString() {
        return "Result{" +
                "resultCode=" + resultCode +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
      }
   */
}
