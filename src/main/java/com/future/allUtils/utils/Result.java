package com.future.allUtils.utils;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result {
    private int code;
    private String msg;
    private Object data;
    public static Result ok(Object data) {
        return new Result(200, "success", data);
    }
    public static Result ok(String msg) {
        return new Result(200, msg, null);
    }
    public static Result error(String msg) {
        return new Result(500, msg, null);
    }


}
