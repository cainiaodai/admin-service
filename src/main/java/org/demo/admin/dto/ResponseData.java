package org.demo.admin.dto;

public class ResponseData<T> {
    private Integer code;
    private String message;
    private T datas;

    public ResponseData() {
    }

    public ResponseData(Integer code, String message, T datas) {
        this.code = code;
        this.message = message;
        this.datas = datas;
    }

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

    public T getDatas() {
        return datas;
    }

    public void setDatas(T datas) {
        this.datas = datas;
    }
}
