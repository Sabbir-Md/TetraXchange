package com.tetraxchange.common.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private int code;
    private String msg;
    private T data;


    public static <T> Result<T>success(T data) {
        Result<T> result = new Result<T>();
        result.setCode(200);
        result.setMsg("Success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<T>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
}